package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.IdentificationTypeGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes.IdentificationType;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoProperties;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper.MpIdentificationTypeMapper;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpIdentificationTypeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Adaptador de https://api.mercadopago.com/v1/identification_types (GET: tipos de documento aceitos). */
@Component
public class MercadoPagoIdentificationTypeGateway implements IdentificationTypeGateway {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoIdentificationTypeGateway.class);
    private static final String IDENTIFICATION_TYPES_PATH = "/v1/identification_types";

    private final RestClient restClient;
    private final String accessToken;

    public MercadoPagoIdentificationTypeGateway(RestClient mercadoPagoRestClient, MercadoPagoProperties properties) {
        this.restClient = mercadoPagoRestClient;
        this.accessToken = properties.accessToken();
    }

    @Override
    public List<IdentificationType> list() {
        MpIdentificationTypeResponse[] response = ServerCredentialCalls.call(accessToken,
                "listar os tipos de documento", IdentificationTypeErrorDescriptions::describe, log,
                () -> restClient.get()
                        .uri(IDENTIFICATION_TYPES_PATH)
                        .header(HttpHeaders.AUTHORIZATION, ServerCredentialCalls.bearer(accessToken))
                        .retrieve()
                        .body(MpIdentificationTypeResponse[].class));
        return MpIdentificationTypeMapper.toDomain(response);
    }
}
