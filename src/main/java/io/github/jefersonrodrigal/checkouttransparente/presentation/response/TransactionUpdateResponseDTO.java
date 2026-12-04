package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Resposta do PUT /api/v1/orders/{id}/transactions/{transactionId}: o meio de pagamento atualizado. */
public record TransactionUpdateResponseDTO(@JsonProperty("payment_method") OrderResponseDTO.PaymentMethod paymentMethod) {
}
