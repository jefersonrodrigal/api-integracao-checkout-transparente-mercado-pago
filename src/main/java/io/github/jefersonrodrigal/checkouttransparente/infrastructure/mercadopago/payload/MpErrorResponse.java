package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Formato de erro da API do Mercado Pago. O OAuth usa message/error/status/cause;
 * a API de Orders pode devolver a lista "errors" (ex.: 402, order criada com transação recusada).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MpErrorResponse(String message, String error, Integer status, Object cause, List<Item> errors) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(String code, String message, Object details) {
    }
}
