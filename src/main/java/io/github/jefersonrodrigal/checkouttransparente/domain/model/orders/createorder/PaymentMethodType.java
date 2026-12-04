package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Tipo do meio de pagamento. */
public enum PaymentMethodType implements CodedEnum {
    CREDIT_CARD("credit_card"),
    DEBIT_CARD("debit_card"),
    TICKET("ticket"),
    BANK_TRANSFER("bank_transfer");

    private final String value;

    PaymentMethodType(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    public boolean isCard() {
        return this == CREDIT_CARD || this == DEBIT_CARD;
    }

    public static PaymentMethodType fromValue(String raw) {
        return CodedEnum.parse(PaymentMethodType.class, raw, "payment_method.type");
    }
}
