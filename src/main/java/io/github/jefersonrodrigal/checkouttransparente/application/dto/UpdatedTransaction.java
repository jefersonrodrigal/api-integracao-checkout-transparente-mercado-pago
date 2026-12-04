package io.github.jefersonrodrigal.checkouttransparente.application.dto;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;

/** Resultado da atualização: o meio de pagamento atualizado e a chave de idempotência usada. */
public record UpdatedTransaction(Order.MethodDetails paymentMethod, String idempotencyKey) {
}
