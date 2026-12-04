package io.github.jefersonrodrigal.checkouttransparente.application.dto;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;

/** Resultado do cancelamento: a order cancelada e a chave de idempotência usada (para repetir com segurança). */
public record CanceledOrder(OrderDetails order, String idempotencyKey) {
}
