package io.github.jefersonrodrigal.checkouttransparente.presentation.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

/**
 * Corpo do POST /api/v1/auth, no mesmo formato do POST /oauth/token do Mercado Pago.
 * client_id, client_secret e grant_type são sempre obrigatórios, como na documentação oficial;
 * o servidor não completa credenciais.
 */
public record CreateAndRefreshTokenRequestDTO(
        @Schema(requiredMode = REQUIRED, description = "Client Secret da aplicação (credenciais de produção)")
        @JsonProperty("client_secret") String clientSecret,
        @Schema(requiredMode = REQUIRED, description = "Client ID (N.º da aplicação)")
        @JsonProperty("client_id") String clientId,
        @Schema(requiredMode = REQUIRED, allowableValues = {"authorization_code", "refresh_token", "client_credentials"})
        @JsonProperty("grant_type") String grantType,
        @Schema(description = "Obrigatório em authorization_code")
        @JsonProperty("code") String code,
        @Schema(description = "PKCE, opcional em authorization_code")
        @JsonProperty("code_verifier") String codeVerifier,
        @Schema(description = "Obrigatório em authorization_code; igual à Redirect URL da aplicação")
        @JsonProperty("redirect_uri") String redirectUri,
        @Schema(description = "Obrigatório em refresh_token")
        @JsonProperty("refresh_token") String refreshToken,
        @Schema(description = "true para credenciais de teste")
        @JsonProperty("test_token") Boolean testToken) {
}
