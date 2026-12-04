package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Valores monetários: a API usa texto com 2 casas decimais ou nenhuma (ex.: "24.50"). */
public final class Amounts {

    private Amounts() {
    }

    /** Lê um valor vindo do cliente. Vazio vira null. */
    public static BigDecimal parse(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        BigDecimal value;
        try {
            value = new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidOrderException(field + " deve ser um número, ex.: \"24.50\"");
        }
        if (value.scale() > 2) {
            throw new InvalidOrderException(field + " aceita no máximo 2 casas decimais");
        }
        if (value.signum() < 0) {
            throw new InvalidOrderException(field + " não pode ser negativo");
        }
        return value.setScale(2, RoundingMode.UNNECESSARY);
    }

    /** Formata para a API: "24.50". */
    public static String format(BigDecimal value) {
        return value == null ? null : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
