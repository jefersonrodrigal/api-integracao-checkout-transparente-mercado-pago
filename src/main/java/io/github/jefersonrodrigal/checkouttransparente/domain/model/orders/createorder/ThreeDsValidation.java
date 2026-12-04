package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Quando executar o 3DS (3D Secure). */
public enum ThreeDsValidation implements CodedEnum {
    ON_FRAUD_RISK("on_fraud_risk"),
    NEVER("never");

    private final String value;

    ThreeDsValidation(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    public static ThreeDsValidation fromValue(String raw) {
        return CodedEnum.parse(ThreeDsValidation.class, raw, "config.online.transaction_security.validation");
    }
}
