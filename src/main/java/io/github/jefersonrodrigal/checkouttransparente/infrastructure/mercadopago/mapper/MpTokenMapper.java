package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.AccessToken;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthTokenRequest;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpTokenRequest;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpTokenResponse;

/** Converte entre o modelo do domínio e o formato do Mercado Pago. */
public final class MpTokenMapper {

    private MpTokenMapper() {
    }

    public static MpTokenRequest toPayload(OAuthTokenRequest request) {
        return new MpTokenRequest(
                request.credentials().clientSecret(),
                request.credentials().clientId(),
                request.grantType().value(),
                request.code(),
                request.codeVerifier(),
                request.redirectUri(),
                request.refreshToken(),
                request.testToken());
    }

    public static AccessToken toDomain(MpTokenResponse response) {
        return new AccessToken(
                response.accessToken(),
                response.tokenType(),
                response.expiresIn(),
                response.scope(),
                response.userId(),
                response.refreshToken(),
                response.publicKey(),
                response.liveMode());
    }
}
