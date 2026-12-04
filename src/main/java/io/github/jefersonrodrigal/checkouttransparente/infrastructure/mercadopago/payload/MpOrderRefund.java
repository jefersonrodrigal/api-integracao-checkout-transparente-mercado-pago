package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Corpo e resposta do POST /v1/orders/{order_id}/refund. */
public final class MpOrderRefund {

    private MpOrderRefund() {
    }

    /** Corpo do reembolso parcial: {"transactions":[{"id":"PAY...","amount":"24.50"}]}. O total vai sem corpo. */
    public record Request(List<Transaction> transactions) {
    }

    public record Transaction(String id, String amount) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(String id, String status, @JsonProperty("status_detail") String statusDetail,
                           Transactions transactions) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Transactions(List<Refund> refunds) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Refund(String id,
                         @JsonProperty("transaction_id") String transactionId,
                         @JsonProperty("reference_id") String referenceId,
                         String amount,
                         String status,
                         @JsonProperty("e2e_id") String e2eId) {
    }
}
