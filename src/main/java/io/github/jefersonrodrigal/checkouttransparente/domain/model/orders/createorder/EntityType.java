package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Tipo de entidade do pagador. */
public enum EntityType implements CodedEnum {
    INDIVIDUAL("individual"),
    ASSOCIATION("association");

    private final String value;

    EntityType(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    public static EntityType fromValue(String raw) {
        return CodedEnum.parse(EntityType.class, raw, "payer.entity_type");
    }
}
