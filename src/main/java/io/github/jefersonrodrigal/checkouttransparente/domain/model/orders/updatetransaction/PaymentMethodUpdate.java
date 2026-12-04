package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentMethodType;

/**
 * Novos dados do meio de pagamento de uma transação (PUT /v1/orders/{order_id}/transactions/{transaction_id}).
 * Na documentação todos os campos são opcionais; aqui exige-se ao menos um e valem as mesmas regras de formato
 * da criação: token de cartão com 32 a 33 caracteres, parcelas de 1 a 36 e statement_descriptor até 50.
 */
public record PaymentMethodUpdate(
        String id,
        PaymentMethodType type,
        String token,
        Integer installments,
        String statementDescriptor) {

    public PaymentMethodUpdate {
        id = blankToNull(id);
        token = blankToNull(token);
        statementDescriptor = blankToNull(statementDescriptor);
        require(id != null || type != null || token != null || installments != null || statementDescriptor != null,
                "payment_method precisa de ao menos um campo: id, type, token, installments ou statement_descriptor");
        require(token == null || (token.length() >= 32 && token.length() <= 33),
                "payment_method.token deve ter entre 32 e 33 caracteres");
        require(installments == null || (installments >= 1 && installments <= 36),
                "payment_method.installments deve estar entre 1 e 36");
        require(statementDescriptor == null || statementDescriptor.length() <= 50,
                "payment_method.statement_descriptor aceita no máximo 50 caracteres");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new InvalidOrderException(message);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public String toString() {
        return "PaymentMethodUpdate[id=" + id + ", type=" + type + ", installments=" + installments + "]";
    }
}
