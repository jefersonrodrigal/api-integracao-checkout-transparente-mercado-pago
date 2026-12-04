package io.github.jefersonrodrigal.checkouttransparente.application.dto;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;

/** Resultado da criação: a order e a chave de idempotência usada (para o cliente poder repetir com segurança). */
public record CreatedOrder(Order order, String idempotencyKey) {
}
