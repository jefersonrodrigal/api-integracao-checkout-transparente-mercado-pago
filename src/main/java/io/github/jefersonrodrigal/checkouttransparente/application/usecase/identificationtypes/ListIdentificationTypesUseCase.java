package io.github.jefersonrodrigal.checkouttransparente.application.usecase.identificationtypes;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.IdentificationTypeGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes.IdentificationType;

import java.util.List;

/**
 * Lista os tipos de documento aceitos no país da conta do MP_ACCESS_TOKEN (GET /v1/identification_types).
 * Serve para montar o formulário do pagador (payer.identification) e validar o número do documento.
 */
public class ListIdentificationTypesUseCase {

    private final IdentificationTypeGateway gateway;

    public ListIdentificationTypesUseCase(IdentificationTypeGateway gateway) {
        this.gateway = gateway;
    }

    public List<IdentificationType> execute() {
        return gateway.list();
    }
}
