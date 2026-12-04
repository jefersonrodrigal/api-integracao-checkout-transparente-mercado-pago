package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Resposta do POST /api/v1/orders/{id}/refund, no formato do Mercado Pago. */
public record RefundResponseDTO(
        String id,
        String status,
        @JsonProperty("status_detail") String statusDetail,
        Transactions transactions) {

    public record Transactions(List<Refund> refunds) {
    }

    public record Refund(
            String id,
            @JsonProperty("transaction_id") String transactionId,
            @JsonProperty("reference_id") String referenceId,
            String amount,
            String status,
            @JsonProperty("e2e_id") String e2eId) {
    }
}
