package io.github.jefersonrodrigal.checkouttransparente.application.dto;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund;

/** Resultado do reembolso e a chave de idempotência usada (para repetir com segurança). */
public record RefundedOrder(OrderRefund refund, String idempotencyKey) {
}
