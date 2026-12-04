package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes.IdentificationType;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpIdentificationTypeResponse;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Converte a resposta do GET /v1/identification_types para o domínio. */
public final class MpIdentificationTypeMapper {

    private MpIdentificationTypeMapper() {
    }

    public static List<IdentificationType> toDomain(MpIdentificationTypeResponse[] response) {
        return Arrays.stream(response)
                .filter(Objects::nonNull)
                .map(t -> new IdentificationType(t.id(), t.name(), t.type(), t.minLength(), t.maxLength()))
                .toList();
    }
}
