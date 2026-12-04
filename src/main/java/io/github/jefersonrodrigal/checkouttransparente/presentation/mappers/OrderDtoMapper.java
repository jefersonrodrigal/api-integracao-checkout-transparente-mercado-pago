package io.github.jefersonrodrigal.checkouttransparente.presentation.mappers;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Address;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Amounts;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.CaptureMode;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.EntityType;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IntegrationData;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.OrderConfig;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.OrderItem;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Payer;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentMethod;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentMethodType;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentRequest;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.ProcessingMode;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.ThreeDsValidation;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.FoundOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.SortBy;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.SortOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.AddTransactionsRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.CreateOrderRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.UpdateTransactionRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.RefundOrderRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.RefundResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.TransactionUpdateResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.TransactionsResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.OrderSearchResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.OrderDetailsResponseDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.OrderResponseDTO;

import java.util.List;

/**
 * Converte entre os DTOs HTTP desta API e o domínio de orders.
 * As regras são validadas pelo próprio domínio ao montar os objetos.
 */
public final class OrderDtoMapper {

    private OrderDtoMapper() {
    }

    public static NewOrder toDomain(CreateOrderRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        List<PaymentRequest> payments = dto.transactions() == null || dto.transactions().payments() == null
                ? null
                : dto.transactions().payments().stream().map(OrderDtoMapper::payment).toList();
        List<OrderItem> items = dto.items() == null ? null : dto.items().stream()
                .map(item -> item == null ? null : new OrderItem(
                        item.title(), Amounts.parse(item.unitPrice(), "items[].unit_price"), item.quantity(),
                        item.description(), item.externalCode(), item.pictureUrl(), item.categoryId(),
                        item.type(), item.warranty(), item.eventDate()))
                .toList();

        return new NewOrder(
                dto.type(),
                dto.externalReference(),
                Amounts.parse(dto.totalAmount(), "total_amount"),
                ProcessingMode.fromValue(dto.processingMode()),
                CaptureMode.fromValue(dto.captureMode()),
                dto.expirationTime(),
                dto.description(),
                payer(dto.payer()),
                dto.shipment() == null ? null : address(dto.shipment().address()),
                payments,
                items,
                integrationData(dto.integrationData()),
                config(dto.config()));
    }

    public static OrderResponseDTO toResponse(Order order) {
        return new OrderResponseDTO(
                order.id(),
                order.type(),
                order.status(),
                order.statusDetail(),
                order.processingMode(),
                order.captureMode(),
                order.externalReference(),
                order.description(),
                Amounts.format(order.totalAmount()),
                Amounts.format(order.totalPaidAmount()),
                order.expirationTime(),
                order.countryCode(),
                order.createdDate(),
                order.lastUpdatedDate(),
                order.clientToken(),
                order.payments().isEmpty() ? null : new OrderResponseDTO.Transactions(
                        order.payments().stream().map(OrderDtoMapper::payment).toList()));
    }

    /** Monta as transações a adicionar; as regras são validadas pelo domínio (PaymentRequest e NewTransactions). */
    public static NewTransactions toNewTransactions(AddTransactionsRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return new NewTransactions(dto.payments() == null ? null : dto.payments().stream()
                .map(p -> p == null ? null : payment(new CreateOrderRequestDTO.Payment(p.amount(), p.paymentMethod(), null, null)))
                .toList());
    }

    public static TransactionsResponseDTO toTransactionsResponse(List<Order.Payment> payments) {
        return new TransactionsResponseDTO(payments.stream().map(OrderDtoMapper::payment).toList());
    }

    /** Monta a atualização do meio de pagamento; as regras são validadas pelo domínio (PaymentMethodUpdate). */
    public static PaymentMethodUpdate toPaymentMethodUpdate(UpdateTransactionRequestDTO dto) {
        if (dto == null || dto.paymentMethod() == null) {
            return null;
        }
        var method = dto.paymentMethod();
        return new PaymentMethodUpdate(method.id(), PaymentMethodType.fromValue(method.type()), method.token(),
                method.installments(), method.statementDescriptor());
    }

    public static TransactionUpdateResponseDTO toTransactionUpdateResponse(Order.MethodDetails method) {
        return new TransactionUpdateResponseDTO(paymentMethod(method));
    }

    /** Sem corpo ou sem transactions: reembolso total. */
    public static RefundRequest toRefundRequest(RefundOrderRequestDTO dto) {
        if (dto == null || dto.transactions() == null) {
            return RefundRequest.full();
        }
        return new RefundRequest(dto.transactions().stream()
                .map(t -> t == null ? null : new RefundRequest.Item(
                        t.id() == null || t.id().isBlank() ? null : new TransactionId(t.id()),
                        Amounts.parse(t.amount(), "transactions[].amount")))
                .toList());
    }

    public static RefundResponseDTO toRefundResponse(OrderRefund refund) {
        return new RefundResponseDTO(refund.id(), refund.status(), refund.statusDetail(),
                new RefundResponseDTO.Transactions(refund.refunds().stream()
                        .map(r -> new RefundResponseDTO.Refund(r.id(), r.transactionId(), r.referenceId(),
                                Amounts.format(r.amount()), r.status(), r.e2eId()))
                        .toList()));
    }

    public static OrderDetailsResponseDTO toDetailsResponse(OrderDetails details) {
        Order order = details.order();
        var integration = details.integrationData();
        var config = details.paymentConfig();
        List<OrderResponseDTO.Payment> payments = order.payments().stream().map(OrderDtoMapper::payment).toList();
        List<OrderDetailsResponseDTO.Chargeback> chargebacks = details.chargebacks().stream()
                .map(cb -> new OrderDetailsResponseDTO.Chargeback(cb.id(), cb.transactionId(), cb.caseId(), cb.status(),
                        cb.references().isEmpty() ? null : cb.references()))
                .toList();
        return new OrderDetailsResponseDTO(
                order.id(),
                order.type(),
                order.processingMode(),
                order.externalReference(),
                Amounts.format(order.totalAmount()),
                Amounts.format(order.totalPaidAmount()),
                integration == null ? null : new OrderSearchResponseDTO.IntegrationData(
                        integration.applicationId(), integration.integratorId(), integration.platformId(),
                        integration.sponsorId() == null ? null : new OrderSearchResponseDTO.Sponsor(integration.sponsorId())),
                details.userId(),
                order.createdDate(),
                order.lastUpdatedDate(),
                order.countryCode(),
                order.status(),
                order.statusDetail(),
                order.captureMode(),
                payments.isEmpty() && chargebacks.isEmpty() ? null
                        : new OrderDetailsResponseDTO.Transactions(payments, chargebacks),
                order.description(),
                details.items().isEmpty() ? null : details.items().stream()
                        .map(item -> new OrderDetailsResponseDTO.Item(item.title(), Amounts.format(item.unitPrice()),
                                item.quantity(), item.description(), item.externalCode(), item.pictureUrl(),
                                item.categoryId(), item.type(), item.warranty(), item.eventDate()))
                        .toList(),
                order.expirationTime(),
                order.clientToken(),
                config == null ? null : new OrderDetailsResponseDTO.Config(new OrderDetailsResponseDTO.PaymentMethodConfig(
                        config.defaultType(),
                        config.installmentsCost(),
                        config.interestFreeType() == null && config.interestFreeValues().isEmpty() && config.availableType() == null
                                ? null
                                : new OrderDetailsResponseDTO.Installments(
                                        config.interestFreeType() == null && config.interestFreeValues().isEmpty() ? null
                                                : new OrderDetailsResponseDTO.InterestFree(config.interestFreeType(),
                                                        config.interestFreeValues().isEmpty() ? null : config.interestFreeValues()),
                                        config.availableType() == null ? null
                                                : new OrderDetailsResponseDTO.Available(config.availableType())))));
    }

    /** Monta os filtros da busca; as regras são validadas pelo domínio (OrderSearchCriteria). */
    public static OrderSearchCriteria toSearchCriteria(String beginDate, String endDate, String externalReference,
                                                       String type, String status, String statusDetail,
                                                       String paymentMethodId, String paymentMethodType,
                                                       Integer page, Integer pageSize, String sortBy, String sortOrder) {
        return new OrderSearchCriteria(
                OrderSearchCriteria.parseDate(beginDate, "begin_date"),
                OrderSearchCriteria.parseDate(endDate, "end_date"),
                externalReference, type, status, statusDetail, paymentMethodId, paymentMethodType,
                page, pageSize, SortBy.fromValue(sortBy), SortOrder.fromValue(sortOrder));
    }

    public static OrderSearchResponseDTO toSearchResponse(OrderSearchResult result) {
        var paging = result.paging();
        return new OrderSearchResponseDTO(
                result.orders().stream().map(OrderDtoMapper::searchItem).toList(),
                paging == null ? null : new OrderSearchResponseDTO.Paging(
                        paging.total(), paging.totalPages(), paging.offset(), paging.limit()));
    }

    private static OrderSearchResponseDTO.Item searchItem(FoundOrder order) {
        var integration = order.integrationData();
        return new OrderSearchResponseDTO.Item(
                order.id(),
                order.type(),
                order.processingMode(),
                order.externalReference(),
                Amounts.format(order.totalAmount()),
                Amounts.format(order.totalPaidAmount()),
                order.userId(),
                order.status(),
                order.statusDetail(),
                order.captureMode(),
                order.currency(),
                order.createdDate(),
                order.lastUpdatedDate(),
                integration == null ? null : new OrderSearchResponseDTO.IntegrationData(
                        integration.applicationId(), integration.integratorId(), integration.platformId(),
                        integration.sponsorId() == null ? null : new OrderSearchResponseDTO.Sponsor(integration.sponsorId())),
                order.payments().isEmpty() ? null : new OrderResponseDTO.Transactions(
                        order.payments().stream().map(OrderDtoMapper::payment).toList()));
    }

    private static PaymentRequest payment(CreateOrderRequestDTO.Payment payment) {
        if (payment == null) {
            return null;
        }
        var method = payment.paymentMethod();
        return new PaymentRequest(
                Amounts.parse(payment.amount(), "transactions.payments[].amount"),
                method == null ? null : new PaymentMethod(method.id(), PaymentMethodType.fromValue(method.type()),
                        method.token(), method.installments(), method.statementDescriptor()),
                payment.expirationTime(),
                payment.dateOfExpiration());
    }

    private static Payer payer(CreateOrderRequestDTO.Payer payer) {
        if (payer == null) {
            return null;
        }
        return new Payer(
                payer.email(),
                EntityType.fromValue(payer.entityType()),
                payer.firstName(),
                payer.lastName(),
                payer.identification() == null ? null
                        : new Payer.Identification(payer.identification().type(), payer.identification().number()),
                payer.phone() == null ? null : new Payer.Phone(payer.phone().areaCode(), payer.phone().number()),
                address(payer.address()));
    }

    private static Address address(CreateOrderRequestDTO.Address address) {
        if (address == null) {
            return null;
        }
        return new Address(address.zipCode(), address.streetName(), address.streetNumber(),
                address.neighborhood(), address.state(), address.city(), address.complement());
    }

    private static IntegrationData integrationData(CreateOrderRequestDTO.IntegrationData data) {
        if (data == null) {
            return null;
        }
        return new IntegrationData(data.integratorId(), data.platformId(),
                data.sponsor() == null ? null : data.sponsor().id());
    }

    private static OrderConfig config(CreateOrderRequestDTO.Config config) {
        if (config == null) {
            return null;
        }
        var security = config.online() == null ? null : config.online().transactionSecurity();
        return new OrderConfig(
                config.location() == null ? null : config.location().stateId(),
                security == null ? null : new OrderConfig.TransactionSecurity(
                        ThreeDsValidation.fromValue(security.validation()), security.liabilityShift()));
    }

    private static OrderResponseDTO.Payment payment(Order.Payment payment) {
        var method = payment.paymentMethod();
        return new OrderResponseDTO.Payment(
                payment.id(),
                payment.status(),
                payment.statusDetail(),
                Amounts.format(payment.amount()),
                Amounts.format(payment.paidAmount()),
                Amounts.format(payment.taxesAmount()),
                payment.referenceId(),
                payment.expirationTime(),
                payment.dateOfExpiration(),
                paymentMethod(method));
    }

    private static OrderResponseDTO.PaymentMethod paymentMethod(Order.MethodDetails method) {
        if (method == null) {
            return null;
        }
        var security = method.transactionSecurity();
        return new OrderResponseDTO.PaymentMethod(
                method.id(), method.type(), method.installments(), Amounts.format(method.installmentAmount()),
                method.statementDescriptor(), method.ticketUrl(), method.barcodeContent(), method.reference(),
                method.verificationCode(), method.financialInstitution(), method.digitableLine(),
                method.qrCode(), method.qrCodeBase64(), method.e2eId(),
                security == null ? null : new OrderResponseDTO.TransactionSecurity(security.validation(),
                        security.liabilityShift(), security.url(), security.id(), security.type(), security.status()));
    }
}
