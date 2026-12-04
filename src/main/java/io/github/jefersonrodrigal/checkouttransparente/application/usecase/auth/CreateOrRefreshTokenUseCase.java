package io.github.jefersonrodrigal.checkouttransparente.application.usecase.auth;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CreateTokenCommand;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OAuthTokenGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidTokenRequestException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.AccessToken;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.GrantType;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthCredentials;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthTokenRequest;

/**
 * Cria ou renova um access token. Java puro: o Spring só faz a ligação (ver UseCaseConfig).
 * Como no POST /oauth/token do Mercado Pago, client_id e client_secret vêm sempre na requisição;
 * o servidor não guarda credenciais OAuth padrão.
 */
public class CreateOrRefreshTokenUseCase {

    private final OAuthTokenGateway gateway;

    public CreateOrRefreshTokenUseCase(OAuthTokenGateway gateway) {
        this.gateway = gateway;
    }

    public AccessToken execute(CreateTokenCommand command) {
        if (command == null) {
            throw new InvalidTokenRequestException("Corpo da requisição é obrigatório");
        }
        OAuthCredentials credentials = new OAuthCredentials(command.clientId(), command.clientSecret());

        OAuthTokenRequest request = new OAuthTokenRequest(
                credentials,
                GrantType.fromValue(command.grantType()),
                command.code(),
                command.codeVerifier(),
                command.redirectUri(),
                command.refreshToken(),
                command.testToken());

        return gateway.requestToken(request);
    }
}
