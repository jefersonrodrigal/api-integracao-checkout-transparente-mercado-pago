package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import com.sun.net.httpserver.HttpServer;
import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.AccessToken;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.GrantType;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthCredentials;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthTokenRequest;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoClientConfig;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MercadoPagoOAuthGatewayTest {

    private HttpServer server;
    private final AtomicReference<String> receivedBody = new AtomicReference<>();
    private volatile int status = 200;
    private volatile String responseBody = "";

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/oauth/token", exchange -> {
            receivedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private MercadoPagoOAuthGateway gateway() {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        MercadoPagoProperties properties = new MercadoPagoProperties(baseUrl, null, null, null);
        return new MercadoPagoOAuthGateway(
                new MercadoPagoClientConfig().mercadoPagoRestClient(RestClient.builder(), properties));
    }

    private static OAuthTokenRequest clientCredentials() {
        return new OAuthTokenRequest(new OAuthCredentials("y", "x"), GrantType.CLIENT_CREDENTIALS,
                null, null, null, null, null);
    }

    @Test
    void sendsSnakeCaseBodyAndMapsResponse() {
        responseBody = """
                {"access_token":"APP_USR-1","token_type":"bearer","expires_in":15552000,
                 "scope":"read write offline_access","user_id":241983636,"refresh_token":"TG-1",
                 "public_key":"APP_USR-pk","live_mode":true}""";

        AccessToken token = gateway().requestToken(new OAuthTokenRequest(
                new OAuthCredentials("id", "secret"), GrantType.REFRESH_TOKEN,
                null, null, null, "TG-0", true));

        String body = receivedBody.get();
        assertTrue(body.contains("\"grant_type\":\"refresh_token\""), body);
        assertTrue(body.contains("\"client_id\":\"id\""), body);
        assertTrue(body.contains("\"client_secret\":\"secret\""), body);
        assertTrue(body.contains("\"refresh_token\":\"TG-0\""), body);
        assertTrue(body.contains("\"test_token\":\"true\""), body);
        assertFalse(body.contains("\"code\""), "null fields must be omitted");
        assertEquals("APP_USR-1", token.accessToken());
        assertEquals(15552000L, token.expiresIn());
        assertEquals(241983636L, token.userId());
        assertEquals("TG-1", token.refreshToken());
        assertEquals(Boolean.TRUE, token.liveMode());
    }

    @Test
    void translatesMercadoPagoError() {
        status = 400;
        responseBody = """
                {"message":"invalid client_id or client_secret","error":"invalid_client","status":400,"cause":[]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway().requestToken(clientCredentials()));

        assertEquals(400, ex.getStatus());
        assertEquals("invalid_client", ex.getCode());
        assertEquals("invalid client_id or client_secret", ex.getMessage());
    }

    @Test
    void fillsMessageWhenMercadoPagoSendsOnlyTheCode() {
        status = 400;
        responseBody = """
                {"error":"invalid_client","status":400,"cause":[]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway().requestToken(clientCredentials()));

        assertEquals("invalid_client", ex.getCode());
        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().contains("client_secret"));
    }
}
