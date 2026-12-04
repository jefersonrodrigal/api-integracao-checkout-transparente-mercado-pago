package io.github.jefersonrodrigal.checkouttransparente.presentation.mappers;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes.IdentificationType;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.IdentificationTypeResponseDTO;

import java.util.List;

/** Converte os tipos de documento do domínio para o DTO HTTP. */
public final class IdentificationTypeDtoMapper {

    private IdentificationTypeDtoMapper() {
    }

    public static List<IdentificationTypeResponseDTO> toResponse(List<IdentificationType> types) {
        return types.stream()
                .map(t -> new IdentificationTypeResponseDTO(t.id(), t.name(), t.type(), t.minLength(), t.maxLength()))
                .toList();
    }
}
