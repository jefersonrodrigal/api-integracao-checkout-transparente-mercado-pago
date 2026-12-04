package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Corpo e resposta do PUT /v1/orders/{order_id}/transactions/{transaction_id}: {"payment_method": {...}}. */
public final class MpTransactionUpdate {

    private MpTransactionUpdate() {
    }

    /** Corpo enviado; campos nulos são omitidos (só o que muda vai na requisição). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Request(@JsonProperty("payment_method") MpOrderRequest.PaymentMethod paymentMethod) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(@JsonProperty("payment_method") MpOrderResponse.PaymentMethod paymentMethod) {
    }
}
