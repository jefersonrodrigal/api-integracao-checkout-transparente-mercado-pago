package io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken;

/** Par de credenciais da aplicação (Client ID = número da aplicação, Client Secret). */
public record OAuthCredentials(String clientId, String clientSecret) {

    public OAuthCredentials {
        Validation.require(clientId, "client_id");
        Validation.require(clientSecret, "client_secret");
    }

    @Override
    public String toString() {
        return "OAuthCredentials[clientId=" + clientId + ", clientSecret=***]";
    }
}
