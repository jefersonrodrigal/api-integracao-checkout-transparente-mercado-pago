package io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken;

/** Token emitido pelo Mercado Pago. */
public record AccessToken(
        String accessToken,
        String tokenType,
        Long expiresIn,
        String scope,
        Long userId,
        String refreshToken,
        String publicKey,
        Boolean liveMode) {

    @Override
    public String toString() {
        return "AccessToken[tokenType=" + tokenType + ", expiresIn=" + expiresIn + ", scope=" + scope
                + ", userId=" + userId + ", liveMode=" + liveMode + "]";
    }
}
