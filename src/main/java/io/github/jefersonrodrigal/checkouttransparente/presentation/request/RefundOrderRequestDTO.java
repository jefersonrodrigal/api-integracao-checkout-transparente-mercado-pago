package io.github.jefersonrodrigal.checkouttransparente.presentation.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Corpo (opcional) do POST /api/v1/orders/{id}/refund, no formato do POST /v1/orders/{order_id}/refund.
 * Sem corpo ou sem transactions: reembolso total. Com uma transação e o valor: reembolso parcial.
 */
public record RefundOrderRequestDTO(
        @Schema(description = "Só para reembolso parcial: a transação e o valor a devolver. No máximo um item. "
                + "Omita para reembolso total.")
        List<Transaction> transactions) {

    public record Transaction(
            @Schema(description = "Id do pagamento a reembolsar", example = "PAY01J67CQQH5904WDBVZEM4JMEP3")
            String id,
            @Schema(description = "Valor a devolver, com 2 casas decimais ou nenhuma", example = "24.50")
            String amount) {
    }
}
