package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Endereço (do pagador ou de entrega). state = sigla com 2 letras. */
public record Address(
        String zipCode,
        String streetName,
        String streetNumber,
        String neighborhood,
        String state,
        String city,
        String complement) {

    public Address {
        Checks.require(state == null || state.length() == 2, "address.state deve ter exatamente 2 caracteres");
    }
}
