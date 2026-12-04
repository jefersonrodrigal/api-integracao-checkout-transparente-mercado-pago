package io.github.jefersonrodrigal.checkouttransparente.domain.exception;

/** Base das violações de regra de negócio. Não depende de framework. */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
