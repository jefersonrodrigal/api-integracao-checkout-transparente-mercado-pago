package io.github.jefersonrodrigal.checkouttransparente.application.dto;

/** Entrada do caso de uso. client_id e client_secret são obrigatórios (vêm do corpo da requisição). */
public record CreateTokenCommand(
        String clientId,
        String clientSecret,
        String grantType,
        String code,
        String codeVerifier,
        String redirectUri,
        String refreshToken,
        Boolean testToken) {

    @Override
    public String toString() {
        return "CreateTokenCommand[clientId=" + clientId + ", grantType=" + grantType + "]";
    }
}
