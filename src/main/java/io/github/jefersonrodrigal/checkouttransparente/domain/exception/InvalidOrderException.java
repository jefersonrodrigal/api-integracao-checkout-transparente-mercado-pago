package io.github.jefersonrodrigal.checkouttransparente.domain.exception;

/** Pedido de criação de order que não respeita as regras do Mercado Pago. */
public class InvalidOrderException extends DomainException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
