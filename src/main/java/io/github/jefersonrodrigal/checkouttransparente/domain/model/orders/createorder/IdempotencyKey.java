package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Valor do header X-Idempotency-Key: entre 1 e 128 caracteres. */
public record IdempotencyKey(String value) {

    public IdempotencyKey {
        Checks.require(value != null && !value.isBlank() && value.length() <= 128,
                "X-Idempotency-Key deve ter entre 1 e 128 caracteres");
    }
}
