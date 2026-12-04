package io.github.jefersonrodrigal.checkouttransparente.application.usecase.auth;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CreateTokenCommand;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.auth.CreateOrRefreshTokenUseCase;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidTokenRequestException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.AccessToken;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.GrantType;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthTokenRequest;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class CreateOrRefreshTokenUseCaseTest {

    private final AtomicReference<OAuthTokenRequest> sent = new AtomicReference<>();
    private final AccessToken token = new AccessToken("APP_USR-1", "bearer", 21600L, "read", 1L, null, null, false);

    private CreateOrRefreshTokenUseCase useCase() {
        return new CreateOrRefreshTokenUseCase(request -> {
            sent.set(request);
            return token;
        });
    }

    private static CreateTokenCommand command(String id, String secret, String grantType,
                                              String code, String redirectUri, String refreshToken) {
        return new CreateTokenCommand(id, secret, grantType, code, null, redirectUri, refreshToken, null);
    }

    @Test
    void sendsCredentialsFromRequestBody() {
        AccessToken result = useCase().execute(command("id", "secret", "client_credentials", null, null, null));

        assertSame(token, result);
        assertEquals("id", sent.get().credentials().clientId());
        assertEquals("secret", sent.get().credentials().clientSecret());
        assertEquals(GrantType.CLIENT_CREDENTIALS, sent.get().grantType());
    }

    @Test
    void rejectsMissingClientId() {
        var ex = assertThrows(InvalidTokenRequestException.class,
                () -> useCase().execute(command(null, "secret", "client_credentials", null, null, null)));
        assertEquals("client_id é obrigatório", ex.getMessage());
        assertNull(sent.get());
    }

    @Test
    void rejectsBlankClientSecret() {
        var ex = assertThrows(InvalidTokenRequestException.class,
                () -> useCase().execute(command("id", " ", "client_credentials", null, null, null)));
        assertEquals("client_secret é obrigatório", ex.getMessage());
        assertNull(sent.get());
    }

    @Test
    void rejectsUnknownGrantType() {
        var ex = assertThrows(InvalidTokenRequestException.class,
                () -> useCase().execute(command("id", "secret", "string", null, null, null)));
        assertTrue(ex.getMessage().startsWith("grant_type inválido"));
    }

    @Test
    void authorizationCodeRequiresCodeAndRedirectUri() {
        var noCode = assertThrows(InvalidTokenRequestException.class,
                () -> useCase().execute(command("id", "secret", "authorization_code", null, "https://x", null)));
        assertEquals("code é obrigatório", noCode.getMessage());

        var noRedirect = assertThrows(InvalidTokenRequestException.class,
                () -> useCase().execute(command("id", "secret", "authorization_code", "TG-1", null, null)));
        assertEquals("redirect_uri é obrigatório", noRedirect.getMessage());
    }

    @Test
    void refreshTokenRequiresRefreshToken() {
        var ex = assertThrows(InvalidTokenRequestException.class,
                () -> useCase().execute(command("id", "secret", "refresh_token", null, null, null)));
        assertEquals("refresh_token é obrigatório", ex.getMessage());
    }

    @Test
    void rejectsNullCommand() {
        assertThrows(InvalidTokenRequestException.class, () -> useCase().execute(null));
    }
}
