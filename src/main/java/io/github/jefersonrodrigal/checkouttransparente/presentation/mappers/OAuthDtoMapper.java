package io.github.jefersonrodrigal.checkouttransparente.presentation.mappers;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CreateTokenCommand;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.AccessToken;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.CreateAndRefreshTokenRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.response.CreateAndRefreshTokenResponseDTO;

/** Converte entre os DTOs HTTP desta API e a camada de aplicação. */
public final class OAuthDtoMapper {

    private OAuthDtoMapper() {
    }

    public static CreateTokenCommand toCommand(CreateAndRefreshTokenRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return new CreateTokenCommand(
                dto.clientId(),
                dto.clientSecret(),
                dto.grantType(),
                dto.code(),
                dto.codeVerifier(),
                dto.redirectUri(),
                dto.refreshToken(),
                dto.testToken());
    }

    public static CreateAndRefreshTokenResponseDTO toResponse(AccessToken token) {
        return new CreateAndRefreshTokenResponseDTO(
                token.accessToken(),
                token.tokenType(),
                token.expiresIn(),
                token.scope(),
                token.userId(),
                token.refreshToken(),
                token.publicKey(),
                token.liveMode());
    }
}
