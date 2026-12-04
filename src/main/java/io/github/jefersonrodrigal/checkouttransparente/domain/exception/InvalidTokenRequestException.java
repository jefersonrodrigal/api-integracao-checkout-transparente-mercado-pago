package io.github.jefersonrodrigal.checkouttransparente.domain.exception;

/** Pedido de token que não respeita as regras do fluxo OAuth escolhido. */
public class InvalidTokenRequestException extends DomainException {

    public InvalidTokenRequestException(String message) {
        super(message);
    }
}
