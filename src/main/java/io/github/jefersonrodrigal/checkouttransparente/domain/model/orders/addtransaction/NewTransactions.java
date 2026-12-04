package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentRequest;

import java.util.List;
import java.util.Objects;

/**
 * Transações a adicionar numa order em modo manual (POST /v1/orders/{order_id}/transactions).
 * Cada pagamento segue as regras da criação (valor &gt; 0, token de cartão com 32 a 33 caracteres,
 * parcelas de 1 a 36, statement_descriptor até 50). A documentação diz que a order aceita no máximo uma
 * transação (erro exceeded_number_of_transactions), então aqui se exige exatamente um pagamento.
 * Regras que dependem da order (modo manual, total_amount, payer.email para Pix/boleto) são do Mercado Pago.
 */
public record NewTransactions(List<PaymentRequest> payments) {

    public static final int MAX_TRANSACTIONS = 1;

    public NewTransactions {
        if (payments == null || payments.isEmpty()) {
            throw new InvalidOrderException("payments é obrigatório: informe o pagamento a adicionar");
        }
        if (payments.stream().anyMatch(Objects::isNull)) {
            throw new InvalidOrderException("payments não pode conter itens nulos");
        }
        if (payments.size() > MAX_TRANSACTIONS) {
            throw new InvalidOrderException("A order aceita no máximo " + MAX_TRANSACTIONS
                    + " transação: envie apenas um pagamento em payments");
        }
        payments = List.copyOf(payments);
    }
}
