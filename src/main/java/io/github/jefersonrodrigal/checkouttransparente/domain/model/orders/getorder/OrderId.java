package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;

/**
 * Id de uma order do Mercado Pago (ex.: ORD01J49MMW3SSBK5PSV3DFR32959), devolvido na criação.
 * A documentação não define o formato; aqui só se aceitam letras, números, "-" e "_" (até 64),
 * o que evita montar um caminho de URL diferente (ex.: com "/" ou "..").
 */
public record OrderId(String value) {

    public OrderId {
        if (value == null || value.isBlank()) {
            throw new InvalidOrderException("id da order é obrigatório");
        }
        value = value.trim();
        if (!value.matches("[A-Za-z0-9_-]{1,64}")) {
            throw new InvalidOrderException("id da order inválido: use o id devolvido na criação (ex.: ORD01J49MMW3SSBK5PSV3DFR32959)");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
