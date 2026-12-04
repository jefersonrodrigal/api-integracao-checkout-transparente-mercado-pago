package io.github.jefersonrodrigal.checkouttransparente.application.usecase.identificationtypes;

import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes.IdentificationType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListIdentificationTypesUseCaseTest {

    @Test
    void returnsWhatTheGatewayLists() {
        var cpf = new IdentificationType("CPF", "CPF", "number", 11, 11);

        var result = new ListIdentificationTypesUseCase(() -> List.of(cpf)).execute();

        assertEquals(List.of(cpf), result);
    }

    @Test
    void propagatesProviderErrors() {
        var useCase = new ListIdentificationTypesUseCase(() -> {
            throw new PaymentProviderException(404, "1004", "Tipos de documento não encontrados.", null, null);
        });

        var ex = assertThrows(PaymentProviderException.class, useCase::execute);
        assertEquals(404, ex.getStatus());
    }
}
