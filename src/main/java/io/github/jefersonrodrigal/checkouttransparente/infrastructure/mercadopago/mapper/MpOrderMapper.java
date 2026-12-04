package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Address;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Amounts;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.CodedEnum;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.OrderConfig;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Payer;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentRequest;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderRequest;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.FoundOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderDetailsResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderSearchResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpTransactionsResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpTransactionUpdate;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Converte entre o modelo do domínio e o formato do Mercado Pago para orders. */
public final class MpOrderMapper {

    private MpOrderMapper() {
    }

    public static MpOrderRequest toPayload(NewOrder order) {
        return new MpOrderRequest(
                order.type(),
                order.externalReference(),
                Amounts.format(order.totalAmount()),
                code(order.processingMode()),
                code(order.captureMode()),
                order.expirationTime(),
                order.description(),
                payer(order.payer()),
                order.shipmentAddress() == null ? null : new MpOrderRequest.Shipment(address(order.shipmentAddress())),
                // Em modo manual "transactions" deve ir null (lista vazia gera order_builder_without_transactions).
                order.payments().isEmpty() ? null
                        : new MpOrderRequest.Transactions(order.payments().stream().map(MpOrderMapper::payment).toList()),
                order.items().isEmpty() ? null : order.items().stream().map(item -> new MpOrderRequest.Item(
                        item.title(), Amounts.format(item.unitPrice()), item.quantity(), item.description(),
                        item.externalCode(), item.pictureUrl(), item.categoryId(), item.type(), item.warranty(),
                        item.eventDate())).toList(),
                order.integrationData() == null ? null : new MpOrderRequest.IntegrationData(
                        order.integrationData().integratorId(),
                        order.integrationData().platformId(),
                        order.integrationData().sponsorId() == null ? null
                                : new MpOrderRequest.Sponsor(order.integrationData().sponsorId())),
                config(order.config()));
    }

    public static Order toDomain(MpOrderResponse response) {
        List<Order.Payment> payments = response.transactions() == null || response.transactions().payments() == null
                ? List.of()
                : response.transactions().payments().stream().filter(Objects::nonNull).map(MpOrderMapper::payment).toList();
        return new Order(
                response.id(),
                response.type(),
                response.status(),
                response.statusDetail(),
                response.processingMode(),
                response.captureMode(),
                response.externalReference(),
                response.description(),
                amount(response.totalAmount()),
                amount(response.totalPaidAmount()),
                response.expirationTime(),
                response.countryCode(),
                response.createdDate(),
                response.lastUpdatedDate(),
                response.clientToken(),
                payments);
    }

    /** Corpo do POST /v1/orders/{order_id}/transactions: {"payments": [...]}, no formato da criação. */
    public static MpOrderRequest.Transactions toTransactionsPayload(NewTransactions transactions) {
        return new MpOrderRequest.Transactions(transactions.payments().stream().map(MpOrderMapper::payment).toList());
    }

    public static List<Order.Payment> toTransactionsDomain(MpTransactionsResponse response) {
        return response.payments() == null ? List.of()
                : response.payments().stream().filter(Objects::nonNull).map(MpOrderMapper::payment).toList();
    }

    /** Corpo do PUT /v1/orders/{order_id}/transactions/{transaction_id}: só os campos informados. */
    public static MpTransactionUpdate.Request toTransactionUpdatePayload(PaymentMethodUpdate update) {
        return new MpTransactionUpdate.Request(new MpOrderRequest.PaymentMethod(
                update.id(), code(update.type()), update.token(), update.installments(), update.statementDescriptor()));
    }

    public static Order.MethodDetails toUpdatedMethodDomain(MpTransactionUpdate.Response response) {
        return methodDetails(response.paymentMethod());
    }

    /** Corpo do reembolso parcial; o reembolso total não tem corpo (null). */
    public static MpOrderRefund.Request toRefundPayload(RefundRequest request) {
        if (request.isFull()) {
            return null;
        }
        return new MpOrderRefund.Request(request.transactions().stream()
                .map(item -> new MpOrderRefund.Transaction(item.id().value(), Amounts.format(item.amount())))
                .toList());
    }

    public static OrderRefund toRefundDomain(MpOrderRefund.Response response) {
        var refunds = response.transactions() == null || response.transactions().refunds() == null
                ? List.<MpOrderRefund.Refund>of() : response.transactions().refunds();
        return new OrderRefund(response.id(), response.status(), response.statusDetail(), refunds.stream()
                .filter(Objects::nonNull)
                .map(r -> new OrderRefund.Refund(r.id(), r.transactionId(), r.referenceId(), amount(r.amount()),
                        r.status(), r.e2eId()))
                .toList());
    }

    /** Resposta do GET /v1/orders/{id}: dados comuns (como na criação) mais os exclusivos da consulta. */
    public static OrderDetails toDetailsDomain(MpOrderDetailsResponse response) {
        var integration = response.integrationData();
        var chargebacks = response.transactions() == null || response.transactions().chargebacks() == null
                ? List.<MpOrderDetailsResponse.Chargeback>of() : response.transactions().chargebacks();
        var items = response.items() == null ? List.<MpOrderDetailsResponse.Item>of() : response.items();
        var paymentConfig = response.config() == null ? null : response.config().paymentMethod();
        var installments = paymentConfig == null ? null : paymentConfig.installments();
        var interestFree = installments == null ? null : installments.interestFree();
        return new OrderDetails(
                toDomain(response.asOrderResponse()),
                response.userId(),
                integration == null ? null : new OrderDetails.Integration(
                        integration.applicationId(), integration.integratorId(), integration.platformId(),
                        integration.sponsor() == null ? null : integration.sponsor().id()),
                items.stream().filter(Objects::nonNull).map(item -> new OrderDetails.Item(
                        item.title(), amount(item.unitPrice()), item.quantity(), item.description(),
                        item.externalCode(), item.pictureUrl(), item.categoryId(), item.type(), item.warranty(),
                        item.eventDate())).toList(),
                chargebacks.stream().filter(Objects::nonNull).map(cb -> new OrderDetails.Chargeback(
                        cb.id(), cb.transactionId(), cb.caseId(), cb.status(), cb.references())).toList(),
                paymentConfig == null ? null : new OrderDetails.PaymentConfig(
                        paymentConfig.defaultType(),
                        paymentConfig.installmentsCost(),
                        interestFree == null ? null : interestFree.type(),
                        interestFree == null ? null : interestFree.values(),
                        installments == null || installments.available() == null ? null : installments.available().type()));
    }

    /** Formato das datas enviadas na busca: RFC 3339 em UTC, com segundos (ex.: 2025-01-01T03:00:00Z). */
    private static final DateTimeFormatter SEARCH_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    /**
     * Query string do GET /v1/orders, só com os filtros informados, na ordem da documentação.
     * As datas vão em UTC ("Z") para não depender de "+" na URL, que alguns servidores leem como espaço.
     */
    public static Map<String, String> toSearchQuery(OrderSearchCriteria criteria) {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("begin_date", utc(criteria.beginDate()));
        query.put("end_date", utc(criteria.endDate()));
        putIfPresent(query, "external_reference", criteria.externalReference());
        putIfPresent(query, "type", criteria.type());
        putIfPresent(query, "status", criteria.status());
        putIfPresent(query, "status_detail", criteria.statusDetail());
        putIfPresent(query, "payment_method_id", criteria.paymentMethodId());
        putIfPresent(query, "payment_method_type", criteria.paymentMethodType());
        putIfPresent(query, "page", criteria.page() == null ? null : criteria.page().toString());
        putIfPresent(query, "page_size", criteria.pageSize() == null ? null : criteria.pageSize().toString());
        putIfPresent(query, "sort_by", code(criteria.sortBy()));
        putIfPresent(query, "sort_order", code(criteria.sortOrder()));
        return query;
    }

    public static OrderSearchResult toSearchDomain(MpOrderSearchResponse response) {
        List<FoundOrder> orders = response.data() == null ? List.of() : response.data().stream()
                .filter(Objects::nonNull)
                .map(MpOrderMapper::foundOrder)
                .toList();
        var paging = response.paging();
        return new OrderSearchResult(orders, paging == null ? null : new OrderSearchResult.Paging(
                number(paging.total()), number(paging.totalPages()), number(paging.offset()), number(paging.limit())));
    }

    private static FoundOrder foundOrder(MpOrderSearchResponse.Item item) {
        List<Order.Payment> payments = item.transactions() == null || item.transactions().payments() == null
                ? List.of()
                : item.transactions().payments().stream().filter(Objects::nonNull).map(MpOrderMapper::payment).toList();
        var integration = item.integrationData();
        return new FoundOrder(
                item.id(),
                item.type(),
                item.processingMode(),
                item.externalReference(),
                amount(item.totalAmount()),
                amount(item.totalPaidAmount()),
                item.userId(),
                item.status(),
                item.statusDetail(),
                item.captureMode(),
                item.currency(),
                item.createdDate(),
                item.lastUpdatedDate(),
                integration == null ? null : new FoundOrder.IntegrationInfo(
                        integration.applicationId(), integration.integratorId(), integration.platformId(),
                        integration.sponsor() == null ? null : integration.sponsor().id()),
                payments);
    }

    private static String utc(OffsetDateTime date) {
        return date.withOffsetSameInstant(ZoneOffset.UTC).format(SEARCH_DATE);
    }

    private static void putIfPresent(Map<String, String> query, String name, String value) {
        if (value != null && !value.isBlank()) {
            query.put(name, value);
        }
    }

    /** paging vem como texto na documentação ("54"); aceita número também. Valor inesperado vira null. */
    private static Long number(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static MpOrderRequest.Payer payer(Payer payer) {
        if (payer == null) {
            return null;
        }
        return new MpOrderRequest.Payer(
                payer.email(),
                code(payer.entityType()),
                payer.firstName(),
                payer.lastName(),
                payer.identification() == null ? null
                        : new MpOrderRequest.Identification(payer.identification().type(), payer.identification().number()),
                payer.phone() == null ? null : new MpOrderRequest.Phone(payer.phone().areaCode(), payer.phone().number()),
                address(payer.address()));
    }

    private static MpOrderRequest.Address address(Address address) {
        if (address == null) {
            return null;
        }
        return new MpOrderRequest.Address(address.zipCode(), address.streetName(), address.streetNumber(),
                address.neighborhood(), address.state(), address.city(), address.complement());
    }

    private static MpOrderRequest.Payment payment(PaymentRequest payment) {
        var method = payment.paymentMethod();
        return new MpOrderRequest.Payment(
                Amounts.format(payment.amount()),
                new MpOrderRequest.PaymentMethod(method.id(), code(method.type()), method.token(),
                        method.installments(), method.statementDescriptor()),
                payment.expirationTime(),
                payment.dateOfExpiration());
    }

    private static MpOrderRequest.Config config(OrderConfig config) {
        if (config == null) {
            return null;
        }
        var security = config.transactionSecurity();
        return new MpOrderRequest.Config(
                config.stateId() == null ? null : new MpOrderRequest.Location(config.stateId()),
                security == null ? null : new MpOrderRequest.Online(
                        new MpOrderRequest.TransactionSecurity(code(security.validation()), security.liabilityShift())));
    }

    private static Order.Payment payment(MpOrderResponse.Payment payment) {
        var method = payment.paymentMethod();
        return new Order.Payment(
                payment.id(),
                payment.status(),
                payment.statusDetail(),
                amount(payment.amount()),
                amount(payment.paidAmount()),
                amount(payment.taxesAmount()),
                payment.referenceId(),
                payment.expirationTime(),
                payment.dateOfExpiration(),
                methodDetails(method));
    }

    private static Order.MethodDetails methodDetails(MpOrderResponse.PaymentMethod method) {
        if (method == null) {
            return null;
        }
        var security = method.transactionSecurity();
        return new Order.MethodDetails(
                method.id(), method.type(), method.installments(), amount(method.installmentAmount()),
                method.statementDescriptor(), method.ticketUrl(), method.barcodeContent(), method.reference(),
                method.verificationCode(), method.financialInstitution(), method.digitableLine(),
                method.qrCode(), method.qrCodeBase64(), method.e2eId(),
                security == null ? null : new Order.Security(security.validation(), security.liabilityShift(),
                        security.url(), security.id(), security.type(), security.status()));
    }

    private static String code(CodedEnum value) {
        return value == null ? null : value.value();
    }

    private static BigDecimal amount(String value) {
        return value == null || value.isBlank() ? null : new BigDecimal(value);
    }
}
