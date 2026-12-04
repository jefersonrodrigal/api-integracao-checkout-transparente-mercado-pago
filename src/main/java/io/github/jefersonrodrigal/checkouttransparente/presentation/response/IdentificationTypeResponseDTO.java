package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Item da resposta do GET /api/v1/identification-types, no formato do GET /v1/identification_types do Mercado Pago. */
public record IdentificationTypeResponseDTO(
        @Schema(description = "Valor de payer.identification.type ao criar a order", example = "CPF") String id,
        @Schema(example = "CPF") String name,
        @Schema(description = "Formato do número do documento", example = "number") String type,
        @Schema(example = "11") @JsonProperty("min_length") Integer minLength,
        @Schema(example = "11") @JsonProperty("max_length") Integer maxLength) {
}
