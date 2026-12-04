package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Item da resposta do GET /v1/identification_types (a resposta é uma lista). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MpIdentificationTypeResponse(
        String id,
        String name,
        String type,
        @JsonProperty("min_length") Integer minLength,
        @JsonProperty("max_length") Integer maxLength) {
}
