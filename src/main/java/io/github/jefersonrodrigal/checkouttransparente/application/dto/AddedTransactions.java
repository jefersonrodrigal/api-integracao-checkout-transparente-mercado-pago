package io.github.jefersonrodrigal.checkouttransparente.application.dto;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;

import java.util.List;

/** Resultado da inclusão de transações: os pagamentos criados e a chave de idempotência usada. */
public record AddedTransactions(List<Order.Payment> payments, String idempotencyKey) {

    public AddedTransactions {
        payments = payments == null ? List.of() : List.copyOf(payments);
    }
}
