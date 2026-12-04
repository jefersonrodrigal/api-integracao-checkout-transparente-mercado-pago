package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/**
 * Meio de pagamento escolhido.
 * id: bandeira ou método (visa, master, debelo, boleto, pix...). token: só para cartões.
 */
public record PaymentMethod(
        String id,
        PaymentMethodType type,
        String token,
        Integer installments,
        String statementDescriptor) {

    public static final String PIX = "pix";
    public static final String BOLETO = "boleto";

    public PaymentMethod {
        Checks.requireText(id, "payment_method.id");
        Checks.require(type != null, "payment_method.type é obrigatório");
        if (type.isCard()) {
            Checks.requireText(token, "payment_method.token");
            Checks.require(token.length() >= 32 && token.length() <= 33,
                    "payment_method.token deve ter entre 32 e 33 caracteres");
        }
        Checks.require(installments == null || (installments >= 1 && installments <= 36),
                "payment_method.installments deve estar entre 1 e 36");
        Checks.maxLength(statementDescriptor, 50, "payment_method.statement_descriptor");
    }

    public boolean isPix() {
        return PIX.equals(id);
    }

    public boolean isBoleto() {
        return BOLETO.equals(id);
    }

    @Override
    public String toString() {
        return "PaymentMethod[id=" + id + ", type=" + type + ", installments=" + installments + "]";
    }
}
