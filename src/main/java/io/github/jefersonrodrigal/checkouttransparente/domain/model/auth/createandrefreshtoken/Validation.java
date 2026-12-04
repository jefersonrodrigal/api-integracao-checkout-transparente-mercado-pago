package io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidTokenRequestException;

final class Validation {

    private Validation() {
    }

    static void require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidTokenRequestException(field + " é obrigatório");
        }
    }
}
