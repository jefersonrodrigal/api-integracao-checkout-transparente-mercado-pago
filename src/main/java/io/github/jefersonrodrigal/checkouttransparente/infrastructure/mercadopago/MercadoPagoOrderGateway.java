package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoProperties;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper.MpOrderMapper;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderDetailsResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpOrderSearchResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpTransactionsResponse;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpTransactionUpdate;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.function.Supplier;

/** Adaptador de https://api.mercadopago.com/v1/orders: POST (criar), GET /{id} (consultar), POST /{id}/process (processar), POST /{id}/transactions (adicionar transações), PUT e DELETE /{id}/transactions/{transaction_id} (atualizar e remover transação) e GET (buscar). */
@Component
public class MercadoPagoOrderGateway implements OrderGateway {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoOrderGateway.class);
    private static final String ORDERS_PATH = "/v1/orders";
    static final String IDEMPOTENCY_HEADER = "X-Idempotency-Key";

    private final RestClient restClient;
    private final String accessToken;

    public MercadoPagoOrderGateway(RestClient mercadoPagoRestClient, MercadoPagoProperties properties) {
        this.restClient = mercadoPagoRestClient;
        this.accessToken = properties.accessToken();
    }

    @Override
    public Order create(NewOrder order, IdempotencyKey idempotencyKey) {
        MpOrderResponse response = call("criar order (idempotency key " + idempotencyKey.value() + ")",
                () -> restClient.post()
                        .uri(ORDERS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .header(IDEMPOTENCY_HEADER, idempotencyKey.value())
                        .body(MpOrderMapper.toPayload(order))
                        .retrieve()
                        .body(MpOrderResponse.class));
        return MpOrderMapper.toDomain(response);
    }

    @Override
    public OrderDetails get(OrderId id) {
        MpOrderDetailsResponse response = call("consultar a order " + id.value(),
                () -> restClient.get()
                        .uri(ORDERS_PATH + "/{id}", id.value())
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .retrieve()
                        .body(MpOrderDetailsResponse.class));
        return MpOrderMapper.toDetailsDomain(response);
    }

    @Override
    public OrderDetails process(OrderId id, IdempotencyKey idempotencyKey) {
        // sem corpo, como no exemplo da documentação
        MpOrderDetailsResponse response = call("processar a order " + id.value()
                        + " (idempotency key " + idempotencyKey.value() + ")",
                () -> restClient.post()
                        .uri(ORDERS_PATH + "/{id}/process", id.value())
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .header(IDEMPOTENCY_HEADER, idempotencyKey.value())
                        .retrieve()
                        .body(MpOrderDetailsResponse.class));
        return MpOrderMapper.toDetailsDomain(response);
    }

    @Override
    public OrderDetails cancel(OrderId id, IdempotencyKey idempotencyKey) {
        // sem corpo, como no exemplo da documentação
        MpOrderDetailsResponse response = call("cancelar a order " + id.value()
                        + " (idempotency key " + idempotencyKey.value() + ")",
                () -> restClient.post()
                        .uri(ORDERS_PATH + "/{id}/cancel", id.value())
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .header(IDEMPOTENCY_HEADER, idempotencyKey.value())
                        .retrieve()
                        .body(MpOrderDetailsResponse.class));
        return MpOrderMapper.toDetailsDomain(response);
    }

    @Override
    public OrderDetails capture(OrderId id, IdempotencyKey idempotencyKey) {
        // sem corpo, como no exemplo da documentação; a resposta traz só id, status e pagamentos
        MpOrderDetailsResponse response = call("capturar a order " + id.value()
                        + " (idempotency key " + idempotencyKey.value() + ")",
                () -> restClient.post()
                        .uri(ORDERS_PATH + "/{id}/capture", id.value())
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .header(IDEMPOTENCY_HEADER, idempotencyKey.value())
                        .retrieve()
                        .body(MpOrderDetailsResponse.class));
        return MpOrderMapper.toDetailsDomain(response);
    }

    @Override
    public OrderRefund refund(OrderId id, RefundRequest request, IdempotencyKey idempotencyKey) {
        MpOrderRefund.Request body = MpOrderMapper.toRefundPayload(request);
        MpOrderRefund.Response response = call((request.isFull() ? "reembolsar totalmente" : "reembolsar parcialmente")
                        + " a order " + id.value() + " (idempotency key " + idempotencyKey.value() + ")",
                () -> {
                    var spec = restClient.post()
                            .uri(ORDERS_PATH + "/{id}/refund", id.value())
                            .header(HttpHeaders.AUTHORIZATION, bearer())
                            .header(IDEMPOTENCY_HEADER, idempotencyKey.value());
                    // reembolso total: sem corpo, como manda a documentação (não enviar valor)
                    if (body != null) {
                        spec = spec.contentType(MediaType.APPLICATION_JSON).body(body);
                    }
                    return spec.retrieve().body(MpOrderRefund.Response.class);
                });
        return MpOrderMapper.toRefundDomain(response);
    }

    @Override
    public java.util.List<Order.Payment> addTransactions(OrderId id, NewTransactions transactions,
                                                         IdempotencyKey idempotencyKey) {
        MpTransactionsResponse response = call("adicionar transações à order " + id.value()
                        + " (idempotency key " + idempotencyKey.value() + ")",
                () -> restClient.post()
                        .uri(ORDERS_PATH + "/{id}/transactions", id.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .header(IDEMPOTENCY_HEADER, idempotencyKey.value())
                        .body(MpOrderMapper.toTransactionsPayload(transactions))
                        .retrieve()
                        .body(MpTransactionsResponse.class));
        return MpOrderMapper.toTransactionsDomain(response);
    }

    @Override
    public Order.MethodDetails updateTransaction(OrderId orderId, TransactionId transactionId,
                                                 PaymentMethodUpdate update, IdempotencyKey idempotencyKey) {
        MpTransactionUpdate.Response response = call("atualizar a transação " + transactionId.value()
                        + " da order " + orderId.value() + " (idempotency key " + idempotencyKey.value() + ")",
                () -> restClient.put()
                        .uri(ORDERS_PATH + "/{orderId}/transactions/{transactionId}", orderId.value(), transactionId.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .header(IDEMPOTENCY_HEADER, idempotencyKey.value())
                        .body(MpOrderMapper.toTransactionUpdatePayload(update))
                        .retrieve()
                        .body(MpTransactionUpdate.Response.class));
        return MpOrderMapper.toUpdatedMethodDomain(response);
    }

    @Override
    public void deleteTransaction(OrderId orderId, TransactionId transactionId) {
        // 204 sem corpo: toBodilessEntity devolve a resposta (não nula) e descarta o corpo
        call("remover a transação " + transactionId.value() + " da order " + orderId.value(),
                () -> restClient.delete()
                        .uri(ORDERS_PATH + "/{orderId}/transactions/{transactionId}", orderId.value(), transactionId.value())
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .retrieve()
                        .toBodilessEntity());
    }

    @Override
    public OrderSearchResult search(OrderSearchCriteria criteria) {
        Map<String, String> query = MpOrderMapper.toSearchQuery(criteria);
        MpOrderSearchResponse response = call("buscar orders",
                () -> restClient.get()
                        .uri(builder -> {
                            builder.path(ORDERS_PATH);
                            // valores como variáveis de URI: são codificados por completo (ex.: ":" e "+")
                            query.keySet().forEach(name -> builder.queryParam(name, "{" + name + "}"));
                            return builder.build(query);
                        })
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .retrieve()
                        .body(MpOrderSearchResponse.class));
        return MpOrderMapper.toSearchDomain(response);
    }

    private String bearer() {
        return ServerCredentialCalls.bearer(accessToken);
    }

    /** Executa a chamada e traduz falhas para PaymentProviderException. */
    private <T> T call(String operation, Supplier<T> request) {
        return ServerCredentialCalls.call(accessToken, operation, OrderErrorDescriptions::describe, log, request);
    }
}
