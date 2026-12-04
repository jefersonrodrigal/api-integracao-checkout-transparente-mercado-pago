package io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidTokenRequestException;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Fluxos OAuth aceitos pelo Mercado Pago no POST /oauth/token. */
public enum GrantType {
    AUTHORIZATION_CODE("authorization_code"),
    REFRESH_TOKEN("refresh_token"),
    CLIENT_CREDENTIALS("client_credentials");

    private final String value;

    GrantType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static GrantType fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidTokenRequestException("grant_type é obrigatório");
        }
        return Arrays.stream(values())
                .filter(type -> type.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new InvalidTokenRequestException(
                        "grant_type inválido. Valores aceitos: " + Arrays.stream(values())
                                .map(GrantType::value)
                                .collect(Collectors.joining(", "))));
    }
}
