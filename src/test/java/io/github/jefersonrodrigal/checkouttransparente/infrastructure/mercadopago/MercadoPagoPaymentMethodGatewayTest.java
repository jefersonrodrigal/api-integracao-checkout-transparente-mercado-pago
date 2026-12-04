package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import com.sun.net.httpserver.HttpServer;
import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods.AvailablePaymentMethod;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoClientConfig;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MercadoPagoPaymentMethodGatewayTest {

    /** Exemplo da documentação: settings e financial_institutions como objeto, processing_modes como texto. */
    private static final String DOC_RESPONSE = """
            [{"id":"visa","name":"visa","payment_type_id":"credit_card","status":"active",
              "secure_thumbnail":"https://www.mercadopago.com/org-img/MP3/API/logos/visa.gif",
              "thumbnail":"http://img.mlstatic.com/org-img/MP3/API/logos/visa.gif",
              "deferred_capture":"supported",
              "settings":{"card_number":{"length":16,"validation":"standard"},
                          "security_code":{"mode":"mandatory","length":3,"card_location":"back"}},
              "additional_info_needed":[null],
              "min_allowed_amount":0.5,"max_allowed_amount":60000,"accreditation_time":2880,
              "financial_institutions":{"id":0,"description":"string"},
              "processing_modes":"aggregator"}]""";

    /** Formato devolvido pela API: listas, BIN e campos extras. */
    private static final String API_RESPONSE = """
            [{"id":"master","name":"Mastercard","payment_type_id":"credit_card","status":"active",
              "deferred_capture":"supported",
              "settings":[{"card_number":{"length":16,"validation":"standard"},
                           "bin":{"pattern":"^(5[1-5])","exclusion_pattern":null,"installments_pattern":"^(5[1-5])"},
                           "security_code":{"length":3,"card_location":"back","mode":"mandatory"}}],
              "additional_info_needed":["cardholder_name","cardholder_identification_number"],
              "min_allowed_amount":0.5,"max_allowed_amount":60000,"accreditation_time":2880,
              "financial_institutions":[],"processing_modes":["aggregator"],"campo_novo":true},
             {"id":"pix","name":"PIX","payment_type_id":"bank_transfer","status":"active",
              "deferred_capture":"does_not_apply","settings":[],"additional_info_needed":[],
              "min_allowed_amount":0.01,"max_allowed_amount":10000000,"accreditation_time":0,
              "financial_institutions":[{"id":"1","description":"PIX"}],"processing_modes":["aggregator"]}]""";

    private HttpServer server;
    private final AtomicReference<String> receivedPath = new AtomicReference<>();
    private final AtomicReference<String> receivedMethod = new AtomicReference<>();
    private final Map<String, String> receivedHeaders = new ConcurrentHashMap<>();
    private volatile int status = 200;
    private volatile String responseBody = "";

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/payment_methods", exchange -> {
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

    private MercadoPagoPaymentMethodGateway gateway(String accessToken) {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        MercadoPagoProperties properties = new MercadoPagoProperties(baseUrl, accessToken, null, null);
        return new MercadoPagoPaymentMethodGateway(
                new MercadoPagoClientConfig().mercadoPagoRestClient(RestClient.builder(), properties), properties);
    }

    @Test
    void getsWithBearerAndReadsDocExample() {
        responseBody = DOC_RESPONSE;

        List<AvailablePaymentMethod> methods = gateway("APP_USR-test-token").list();

        assertEquals("GET", receivedMethod.get());
        assertEquals("/v1/payment_methods", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals(1, methods.size());
        AvailablePaymentMethod visa = methods.getFirst();
        assertEquals("visa", visa.id());
        assertEquals("credit_card", visa.paymentTypeId());
        assertEquals("supported", visa.deferredCapture());
        assertEquals(16, visa.settings().getFirst().cardNumber().length());
        assertEquals("back", visa.settings().getFirst().securityCode().cardLocation());
        assertEquals(List.of(), visa.additionalInfoNeeded(), "[null] vira lista vazia");
        assertEquals(new BigDecimal("0.5"), visa.minAllowedAmount());
        assertEquals(0, visa.maxAllowedAmount().compareTo(new BigDecimal("60000")));
        assertEquals(2880, visa.accreditationTime());
        assertEquals("0", visa.financialInstitutions().getFirst().id());
        assertEquals(List.of("aggregator"), visa.processingModes());
    }

    @Test
    void readsApiFormatWithListsAndBin() {
        responseBody = API_RESPONSE;

        List<AvailablePaymentMethod> methods = gateway("token").list();

        assertEquals(List.of("master", "pix"), methods.stream().map(AvailablePaymentMethod::id).toList());
        var master = methods.getFirst();
        assertEquals("^(5[1-5])", master.settings().getFirst().bin().pattern());
        assertNull(master.settings().getFirst().bin().exclusionPattern());
        assertEquals(List.of("cardholder_name", "cardholder_identification_number"), master.additionalInfoNeeded());
        var pix = methods.get(1);
        assertEquals("bank_transfer", pix.paymentTypeId());
        assertTrue(pix.settings().isEmpty());
        assertEquals("PIX", pix.financialInstitutions().getFirst().description());
    }

    @Test
    void emptyListIsValid() {
        responseBody = "[]";
        assertTrue(gateway("token").list().isEmpty());
    }

    @Test
    void rejectedServerTokenBecomes502() {
        status = 401;
        responseBody = """
                {"message":"unauthorized","error":"unauthorized","status":401,"cause":[]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class, () -> gateway("token").list());

        assertEquals(502, ex.getStatus());
        assertEquals("provider_authentication_failed", ex.getCode());
    }

    @Test
    void notFoundUsesDocDescription() {
        status = 404;
        responseBody = """
                {"error":"not_found","status":404,"cause":[]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class, () -> gateway("token").list());

        assertEquals(404, ex.getStatus());
        assertEquals("not_found", ex.getCode());
        assertEquals("Recurso não encontrado.", ex.getMessage());
    }

    @Test
    void failsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class, () -> gateway(null).list());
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
