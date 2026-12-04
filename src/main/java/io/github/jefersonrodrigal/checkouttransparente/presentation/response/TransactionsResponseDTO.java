package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import java.util.List;

/** Resposta do POST /api/v1/orders/{id}/transactions: os pagamentos criados. */
public record TransactionsResponseDTO(List<OrderResponseDTO.Payment> payments) {
}
