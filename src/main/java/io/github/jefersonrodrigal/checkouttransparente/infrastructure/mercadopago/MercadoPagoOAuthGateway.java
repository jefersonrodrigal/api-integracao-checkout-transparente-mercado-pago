package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OAuthTokenGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.AccessToken;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthTokenRequest;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper.MpTokenMapper;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpTokenResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/** Adaptador do POST https://api.mercadopago.com/oauth/token. */
@Component
public class MercadoPagoOAuthGateway implements OAuthTokenGateway {

    private static final String OAUTH_TOKEN_PATH = "/oauth/token";

    private final RestClient restClient;

    public MercadoPagoOAuthGateway(RestClient mercadoPagoRestClient) {
        this.restClient = mercadoPagoRestClient;
    }

    @Override
    public AccessToken requestToken(OAuthTokenRequest request) {
        try {
            MpTokenResponse response = restClient.post()
                    .uri(OAUTH_TOKEN_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(MpTokenMapper.toPayload(request))
                    .retrieve()
                    .body(MpTokenResponse.class);
            if (response == null) {
                throw new PaymentProviderException(502, "empty_response",
                        "O Mercado Pago respondeu sem corpo.", null, null);
            }
            return MpTokenMapper.toDomain(response);
        } catch (RestClientResponseException ex) {
            throw MercadoPagoErrors.translate(ex, OAuthErrorDescriptions::describe);
        } catch (ResourceAccessException ex) {
            throw MercadoPagoErrors.unavailable(ex);
        }
    }
}
