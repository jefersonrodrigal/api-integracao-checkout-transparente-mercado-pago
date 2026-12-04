package io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken;

/**
 * Pedido de criação/renovação de token. As regras de cada fluxo ficam aqui:
 * <ul>
 *   <li>authorization_code: exige code e redirect_uri (igual à Redirect URL da aplicação);</li>
 *   <li>refresh_token: exige refresh_token;</li>
 *   <li>client_credentials: só as credenciais.</li>
 * </ul>
 * testToken = true pede credenciais de sandbox.
 */
public record OAuthTokenRequest(
        OAuthCredentials credentials,
        GrantType grantType,
        String code,
        String codeVerifier,
        String redirectUri,
        String refreshToken,
        Boolean testToken) {

    public OAuthTokenRequest {
        if (credentials == null) {
            throw new IllegalArgumentException("credentials é obrigatório");
        }
        if (grantType == null) {
            throw new IllegalArgumentException("grantType é obrigatório");
        }
        switch (grantType) {
            case AUTHORIZATION_CODE -> {
                Validation.require(code, "code");
                Validation.require(redirectUri, "redirect_uri");
            }
            case REFRESH_TOKEN -> Validation.require(refreshToken, "refresh_token");
            case CLIENT_CREDENTIALS -> { }
        }
    }
}
