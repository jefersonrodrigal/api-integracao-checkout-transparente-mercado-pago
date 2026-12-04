package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import com.sun.net.httpserver.HttpServer;
import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes.IdentificationType;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoClientConfig;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MercadoPagoIdentificationTypeGatewayTest {

    /** Exemplo da documentação mais o CNPJ, um item nulo e um campo desconhecido. */
    private static final String RESPONSE = """
            [{"id":"CPF","name":"CPF","type":"number","min_length":11,"max_length":11},
             null,
             {"id":"CNPJ","name":"CNPJ","type":"number","min_length":14,"max_length":14,"campo_novo":true}]""";

    private HttpServer server;
    private final AtomicReference<String> receivedPath = new AtomicReference<>();
    private final AtomicReference<String> receivedMethod = new AtomicReference<>();
    private final Map<String, String> receivedHeaders = new ConcurrentHashMap<>();
    private volatile int status = 200;
    private volatile String responseBody = "";

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/identification_types", exchange -> {
            receivedPath.set(exchange.getRequestURI().getRawPath());
            receivedMethod.set(exchange.getRequestMethod());
            exchange.getRequestHeaders().forEach((name, values) -> receivedHeaders.put(name.toLowerCase(), values.getFirst()));
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private MercadoPagoIdentificationTypeGateway gateway(String accessToken) {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        MercadoPagoProperties properties = new MercadoPagoProperties(baseUrl, accessToken, null, null);
        return new MercadoPagoIdentificationTypeGateway(
                new MercadoPagoClientConfig().mercadoPagoRestClient(RestClient.builder(), properties), properties);
    }

    @Test
    void getsWithBearerAndReadsTypes() {
        responseBody = RESPONSE;

        List<IdentificationType> types = gateway("APP_USR-test-token").list();

        assertEquals("GET", receivedMethod.get());
        assertEquals("/v1/identification_types", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals(List.of(
                new IdentificationType("CPF", "CPF", "number", 11, 11),
                new IdentificationType("CNPJ", "CNPJ", "number", 14, 14)), types);
    }

    @Test
    void emptyListIsValid() {
        responseBody = "[]";
        assertTrue(gateway("token").list().isEmpty());
    }

    @Test
    void credentialsRequiredBecomes502() {
        status = 401;
        responseBody = """
                {"message":"","error":"1000","status":401,"cause":[]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class, () -> gateway("token").list());

        assertEquals(502, ex.getStatus());
        assertEquals("provider_authentication_failed", ex.getCode());
    }

    @Test
    void notFoundUsesDocDescription() {
        status = 404;
        responseBody = """
                {"error":"1004","status":404,"cause":[]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class, () -> gateway("token").list());

        assertEquals(404, ex.getStatus());
        assertEquals("1004", ex.getCode());
        assertEquals("Tipos de documento não encontrados.", ex.getMessage());
    }

    @Test
    void failsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class, () -> gateway(" ").list());
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    @Test
    void unreachableProviderBecomes503() {
        server.stop(0);
        PaymentProviderException ex = assertThrows(PaymentProviderException.class, () -> gateway("token").list());
        assertEquals(503, ex.getStatus());
    }
}
