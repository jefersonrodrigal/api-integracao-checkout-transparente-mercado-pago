package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;

/**
 * Id de uma transação (pagamento) da order, ex.: PAY01J67CQQH5904WDBVZEM4JMEP3, devolvido na criação
 * ou ao adicionar a transação. Como no id da order, só se aceitam letras, números, "-" e "_" (até 64),
 * o que evita alterar o caminho da URL chamada.
 */
public record TransactionId(String value) {

    public TransactionId {
        if (value == null || value.isBlank()) {
            throw new InvalidOrderException("id da transação é obrigatório");
        }
        value = value.trim();
        if (!value.matches("[A-Za-z0-9_-]{1,64}")) {
            throw new InvalidOrderException(
                    "id da transação inválido: use o id do pagamento (ex.: PAY01J67CQQH5904WDBVZEM4JMEP3)");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
