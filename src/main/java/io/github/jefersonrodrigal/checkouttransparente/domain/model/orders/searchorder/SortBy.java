package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.CodedEnum;

/** Campo de ordenação da busca (padrão do Mercado Pago: created_date). */
public enum SortBy implements CodedEnum {
    CREATED_DATE("created_date"),
    LAST_UPDATED_DATE("last_updated_date");

    private final String value;

    SortBy(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }

    public static SortBy fromValue(String raw) {
        return CodedEnum.parse(SortBy.class, raw, "sort_by");
    }
}
