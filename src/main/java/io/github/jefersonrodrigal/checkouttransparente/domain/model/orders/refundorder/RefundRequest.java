package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Pedido de reembolso de uma order (POST /v1/orders/{order_id}/refund).
 * Sem transações, o reembolso é total. Para um reembolso parcial, informe a transação e o valor a devolver.
 * A documentação aceita no máximo uma transação. Se o valor passa do disponível, o Mercado Pago responde
 * refund_amount_exceeds.
 */
public record RefundRequest(List<Item> transactions) {

    public static final int MAX_TRANSACTIONS = 1;

    public RefundRequest {
        transactions = transactions == null ? List.of() : transactions;
        if (transactions.stream().anyMatch(Objects::isNull)) {
            throw new InvalidOrderException("transactions não pode conter itens nulos");
        }
        if (transactions.size() > MAX_TRANSACTIONS) {
            throw new InvalidOrderException("O reembolso aceita no máximo " + MAX_TRANSACTIONS
                    + " transação: envie apenas um item em transactions");
        }
        transactions = List.copyOf(transactions);
    }

    /** Reembolso total: nenhuma transação nem valor. */
    public static RefundRequest full() {
        return new RefundRequest(List.of());
    }

    public boolean isFull() {
        return transactions.isEmpty();
    }

    /** Transação a reembolsar parcialmente: o id do pagamento e o valor a devolver (maior que zero). */
    public record Item(TransactionId id, BigDecimal amount) {

        public Item {
            if (id == null) {
                throw new InvalidOrderException("transactions[].id é obrigatório no reembolso parcial");
            }
            if (amount == null) {
                throw new InvalidOrderException("transactions[].amount é obrigatório no reembolso parcial; "
                        + "para reembolso total, não envie transactions");
            }
            if (amount.signum() <= 0) {
                throw new InvalidOrderException("transactions[].amount deve ser maior que zero");
            }
        }
    }
}
