package io.github.jefersonrodrigal.checkouttransparente.application.dto;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;

/** Resultado da captura: a order capturada e a chave de idempotência usada (para repetir com segurança). */
public record CapturedOrder(OrderDetails order, String idempotencyKey) {
}
