package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Corpo exato do POST https://api.mercadopago.com/oauth/token. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MpTokenRequest(
        @JsonProperty("client_secret") String clientSecret,
        @JsonProperty("client_id") String clientId,
        @JsonProperty("grant_type") String grantType,
        @JsonProperty("code") String code,
        @JsonProperty("code_verifier") String codeVerifier,
        @JsonProperty("redirect_uri") String redirectUri,
        @JsonProperty("refresh_token") String refreshToken,
        // A documentação envia test_token como texto ("true"/"false").
        @JsonProperty("test_token") @JsonFormat(shape = JsonFormat.Shape.STRING) Boolean testToken) {
}
