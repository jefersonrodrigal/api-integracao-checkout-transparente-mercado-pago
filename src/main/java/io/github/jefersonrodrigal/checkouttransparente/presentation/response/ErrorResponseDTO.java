package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Formato de erro desta API. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(String message, String error, Integer status, Object cause) {
}
