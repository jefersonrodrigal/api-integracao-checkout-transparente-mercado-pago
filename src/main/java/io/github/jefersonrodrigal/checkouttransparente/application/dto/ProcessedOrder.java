package io.github.jefersonrodrigal.checkouttransparente.application.dto;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;

/** Resultado do processamento: a order atualizada e a chave de idempotência usada (para repetir com segurança). */
public record ProcessedOrder(OrderDetails order, String idempotencyKey) {
}
