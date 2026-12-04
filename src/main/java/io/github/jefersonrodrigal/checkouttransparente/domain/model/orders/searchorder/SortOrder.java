package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.CodedEnum;

/** Direção da ordenação (padrão do Mercado Pago: desc). */
public enum SortOrder implements CodedEnum {
    ASC("asc"),
    DESC("desc");

    private final String value;

    SortOrder(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    public static SortOrder fromValue(String raw) {
        return CodedEnum.parse(SortOrder.class, raw, "sort_order");
    }
}
