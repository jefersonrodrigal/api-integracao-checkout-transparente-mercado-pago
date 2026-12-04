package io.github.jefersonrodrigal.checkouttransparente.presentation.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Corpo do PUT /api/v1/orders/{id}/transactions/{transactionId}, no formato do
 * PUT /v1/orders/{order_id}/transactions/{transaction_id}. Envie só os campos que mudam.
 */
public record UpdateTransactionRequestDTO(
        @Schema(description = "Novos dados do meio de pagamento. Ao menos um campo é obrigatório.")
        @JsonProperty("payment_method") CreateOrderRequestDTO.PaymentMethod paymentMethod) {
}
