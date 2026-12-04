package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;

final class Checks {

    private Checks() {
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    static void require(boolean condition, String message) {
        if (!condition) {
            throw new InvalidOrderException(message);
        }
    }

    static void requireText(String value, String field) {
        require(!isBlank(value), field + " é obrigatório");
    }

    static void maxLength(String value, int max, String field) {
        require(value == null || value.length() <= max, field + " aceita no máximo " + max + " caracteres");
    }
}
