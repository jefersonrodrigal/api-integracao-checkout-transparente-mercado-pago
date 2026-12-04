package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import com.sun.net.httpserver.HttpServer;
import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.ProcessingMode;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentMethodType;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.FoundOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.SortBy;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.SortOrder;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoClientConfig;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder.OrderFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class MercadoPagoOrderGatewayTest {

    private static final IdempotencyKey KEY = new IdempotencyKey("key-123");

    private HttpServer server;
    private final AtomicReference<String> receivedBody = new AtomicReference<>();
    private final AtomicReference<String> receivedQuery = new AtomicReference<>();
    private final AtomicReference<String> receivedPath = new AtomicReference<>();
    private final AtomicReference<String> receivedMethod = new AtomicReference<>();
    private final Map<String, String> receivedHeaders = new ConcurrentHashMap<>();
    private volatile int status = 201;
    private volatile String responseBody = "";

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/orders", exchange -> {
            receivedQuery.set(exchange.getRequestURI().getRawQuery());
            receivedPath.set(exchange.getRequestURI().getRawPath());
            receivedMethod.set(exchange.getRequestMethod());
            receivedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.getRequestHeaders().forEach((name, values) -> receivedHeaders.put(name.toLowerCase(), values.getFirst()));
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length); // -1 = sem corpo (ex.: 204)
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    private MercadoPagoOrderGateway gateway(String accessToken) {
        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        MercadoPagoProperties properties = new MercadoPagoProperties(baseUrl, accessToken, null, null);
        return new MercadoPagoOrderGateway(
                new MercadoPagoClientConfig().mercadoPagoRestClient(RestClient.builder(), properties), properties);
    }

    @Test
    void sendsHeadersAndBodyInMercadoPagoFormat() {
        responseBody = """
                {"id":"ORDTST01","type":"online","status":"action_required","status_detail":"waiting_transfer",
                 "processing_mode":"automatic","capture_mode":"automatic_async","external_reference":"ref_1",
                 "total_amount":"100.00","country_code":"BR","created_date":"2025-11-26T11:56:55.928Z",
                 "transactions":{"payments":[{"id":"PAY01","amount":"100.00","taxes_amount":"0.50",
                   "status":"action_required","status_detail":"waiting_transfer","expiration_time":"P1D",
                   "payment_method":{"id":"pix","type":"bank_transfer","ticket_url":"https://mp/ticket",
                     "qr_code":"000201...","qr_code_base64":"iVBOR...","e2e_id":null}}]},
                 "campo_novo":"ignorado"}""";

        Order order = gateway("APP_USR-test-token").create(
                order("ref_1", "100", payer("buyer@example.com"), pix("100")), KEY);

        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertTrue(receivedHeaders.get("content-type").startsWith("application/json"));

        String body = receivedBody.get();
        assertTrue(body.contains("\"type\":\"online\""), body);
        assertTrue(body.contains("\"total_amount\":\"100.00\""), body);
        assertTrue(body.contains("\"processing_mode\":\"automatic\""), body);
        assertTrue(body.contains("\"amount\":\"100.00\""), body);
        assertTrue(body.contains("\"payment_method\":{\"id\":\"pix\",\"type\":\"bank_transfer\"}"), body);
        assertTrue(body.contains("\"external_reference\":\"ref_1\""), body);
        assertTrue(body.contains("\"payer\":{\"email\":\"buyer@example.com\"}"), body);
        assertFalse(body.contains("null"), "campos nulos devem ser omitidos: " + body);

        assertEquals("ORDTST01", order.id());
        assertEquals("action_required", order.status());
        assertEquals("waiting_transfer", order.statusDetail());
        assertEquals(new BigDecimal("100.00"), order.totalAmount());
        assertEquals(1, order.payments().size());
        Order.Payment payment = order.payments().getFirst();
        assertEquals(new BigDecimal("0.50"), payment.taxesAmount());
        assertEquals("000201...", payment.paymentMethod().qrCode());
        assertEquals("https://mp/ticket", payment.paymentMethod().ticketUrl());
    }

    @Test
    void manualModeSendsNoTransactions() {
        responseBody = """
                {"id":"ORD2","status":"created","status_detail":"created","processing_mode":"manual"}""";
        NewOrder manual = new NewOrder(null, "ref_2", new BigDecimal("10"), ProcessingMode.MANUAL, null, "PT2H",
                null, null, null, List.of(), null, null, null);

        Order order = gateway("token").create(manual, KEY);

        assertFalse(receivedBody.get().contains("transactions"), receivedBody.get());
        assertTrue(receivedBody.get().contains("\"expiration_time\":\"PT2H\""), receivedBody.get());
        assertEquals("created", order.status());
        assertTrue(order.payments().isEmpty());
    }

    @Test
    void translatesErrorsListFormat() {
        status = 409;
        responseBody = """
                {"errors":[{"code":"idempotency_key_already_used","message":"The idempotency key was already used",
                  "details":[]}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").create(order("ref_1", "24.50", null, card("24.50")), KEY));

        assertEquals(409, ex.getStatus());
        assertEquals("idempotency_key_already_used", ex.getCode());
        assertEquals("The idempotency key was already used", ex.getMessage());
        assertNotNull(ex.getDetails());
    }

    @Test
    void describesErrorCodeWhenMessageIsMissing() {
        status = 400;
        responseBody = """
                {"errors":[{"code":"invalid_total_amount"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").create(order("ref_1", "24.50", null, card("24.50")), KEY));

        assertEquals("invalid_total_amount", ex.getCode());
        assertTrue(ex.getMessage().contains("total_amount"), ex.getMessage());
    }

    @Test
    void rejectedServerTokenBecomes502InsteadOf401() {
        status = 401;
        responseBody = """
                {"errors":[{"code":"invalid_credentials","message":"Invalid credentials"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").create(order("ref_1", "24.50", null, card("24.50")), KEY));

        assertEquals(502, ex.getStatus());
        assertEquals("provider_authentication_failed", ex.getCode());
        assertTrue(ex.getMessage().contains("MP_ACCESS_TOKEN"), ex.getMessage());
        Map<?, ?> details = assertInstanceOf(Map.class, ex.getDetails());
        assertEquals(401, details.get("provider_status"));
        assertEquals("invalid_credentials", details.get("provider_code"));
    }

    @Test
    void forbiddenServerTokenBecomes502() {
        status = 403;
        responseBody = """
                {"message":"forbidden","error":"unauthorized"}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").create(order("ref_1", "24.50", null, card("24.50")), KEY));

        assertEquals(502, ex.getStatus());
        assertEquals(403, ((Map<?, ?>) ex.getDetails()).get("provider_status"));
    }

    @Test
    void failsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(" ").create(order("ref_1", "24.50", null, card("24.50")), KEY));

        assertEquals("missing_access_token", ex.getCode());
        assertTrue(ex.getMessage().contains("MP_ACCESS_TOKEN"));
        assertNull(receivedBody.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- GET /v1/orders (busca) ----------

    private static OrderSearchCriteria searchCriteria() {
        return new OrderSearchCriteria(
                OffsetDateTime.parse("2026-11-20T00:00:00-03:00"), OffsetDateTime.parse("2026-12-04T23:59:59Z"),
                "ref_1", "online", "processed", null, "pix", "bank_transfer", 2, 50,
                SortBy.LAST_UPDATED_DATE, SortOrder.ASC);
    }

    @Test
    void searchSendsFiltersAsQueryString() {
        responseBody = """
                {"data":[],"paging":{"total":"0","total_pages":"0","offset":"0","limit":"50"}}""";

        gateway("APP_USR-test-token").search(searchCriteria());

        assertEquals("GET", receivedMethod.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertNull(receivedHeaders.get("x-idempotency-key"));
        assertEquals("begin_date=2026-11-20T03%3A00%3A00Z&end_date=2026-12-04T23%3A59%3A59Z"
                + "&external_reference=ref_1&type=online&status=processed&payment_method_id=pix"
                + "&payment_method_type=bank_transfer&page=2&page_size=50&sort_by=last_updated_date&sort_order=asc",
                receivedQuery.get());
    }

    @Test
    void searchSendsOnlyRequiredDatesWhenNoFilter() {
        responseBody = "{\"data\":[]}";
        gateway("token").search(new OrderSearchCriteria(
                OffsetDateTime.parse("2026-11-20T00:00:00Z"), OffsetDateTime.parse("2026-12-04T00:00:00Z"),
                null, null, null, null, null, null, null, null, null, null));

        assertEquals("begin_date=2026-11-20T00%3A00%3A00Z&end_date=2026-12-04T00%3A00%3A00Z", receivedQuery.get());
    }

    @Test
    void searchReadsDocumentationResponse() {
        status = 200;
        responseBody = """
                {"data":[{"id":"ORD01K9SN1Q5959CGN8QGW00EH7V5","type":"online","processing_mode":"automatic",
                  "external_reference":"ext_ref_1234","total_amount":"50.00","total_paid_amount":"50.00",
                  "user_id":"12345","status":"processed","status_detail":"accredited","capture_mode":"automatic",
                  "currency":"BRL","created_date":"2024-08-26T13:06:51.045317772Z",
                  "last_updated_date":"2024-08-26T13:06:51.045317772Z",
                  "integration_data":{"application_id":"1234","integrator_id":"dev_123","platform_id":"1234567890",
                    "sponsor":{"id":null}},
                  "transactions":{"payments":[null,{"id":"PAY01","amount":"50.00","status":"processed",
                    "payment_method":{"id":"pix","type":"bank_transfer"}}]}}],
                 "paging":{"total":"54","total_pages":"3","offset":"0","limit":20}}""";

        OrderSearchResult result = gateway("token").search(searchCriteria());

        assertEquals(1, result.orders().size());
        FoundOrder order = result.orders().getFirst();
        assertEquals("ORD01K9SN1Q5959CGN8QGW00EH7V5", order.id());
        assertEquals(new BigDecimal("50.00"), order.totalPaidAmount());
        assertEquals("12345", order.userId());
        assertEquals("BRL", order.currency());
        assertEquals("1234", order.integrationData().applicationId());
        assertNull(order.integrationData().sponsorId());
        assertEquals(1, order.payments().size(), "pagamentos nulos (como no exemplo da documentação) são ignorados");
        assertEquals("pix", order.payments().getFirst().paymentMethod().id());
        assertEquals(new OrderSearchResult.Paging(54L, 3L, 0L, 20L), result.paging());
    }

    @Test
    void searchTranslatesInvalidSearchParams() {
        status = 400;
        responseBody = """
                {"errors":[{"code":"invalid_search_params","message":"date range: maximum allowed is 1 month"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").search(searchCriteria()));

        assertEquals(400, ex.getStatus());
        assertEquals("invalid_search_params", ex.getCode());
        assertEquals("date range: maximum allowed is 1 month", ex.getMessage());
    }

    @Test
    void searchRejectedTokenBecomes502() {
        status = 401;
        responseBody = """
                {"errors":[{"code":"invalid_credentials"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").search(searchCriteria()));

        assertEquals(502, ex.getStatus());
        assertEquals("provider_authentication_failed", ex.getCode());
    }

    @Test
    void searchFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("").search(searchCriteria()));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- GET /v1/orders/{id} (consulta) ----------

    /** Exemplo de resposta da documentação do GET /v1/orders/{id} (warranty como texto, payment_method todo nulo). */
    private static final String GET_DOC_RESPONSE = """
            {"id":"ORD01J49MMW3SSBK5PSV3DFR32959","processing_mode":"automatic","external_reference":"ext_ref_1234",
             "total_amount":"50.00","integration_data":{"application_id":"1234","integrator_id":"dev_123",
               "platform_id":"1234567890","sponsor":{"id":"SPONSOR1"}},
             "user_id":"12345","created_date":"2024-08-26T13:06:51.045317772Z",
             "last_updated_date":"2024-08-26T13:06:51.045317772Z","country_code":"BRA","type":"online",
             "status":"processed","status_detail":"accredited","capture_mode":"automatic","total_paid_amount":"50.00",
             "transactions":{"payments":[{"id":"PAY01J67CQQH5904WDBVZEM4JMEP3","amount":"24.50","paid_amount":"47.28",
               "taxes_amount":"0.50","date_of_expiration":"2027-12-31T10:00:00.000-04:00",
               "reference_id":"01JEVQM899NWSQC4FYWWW7KTF9","status":"processed","status_detail":"accredited",
               "payment_method":{"id":null,"type":null,"token":null,"installments":null,"installment_amount":null,
                 "statement_descriptor":null,"ticket_url":null,"barcode_content":null,"reference":null,
                 "verification_code":null,"financial_institution":null,"digitable_line":null,"qr_code":null,
                 "qr_code_base64":null,"e2e_id":null}}],
               "chargebacks":[{"id":"CBK01J67CQQH5904WDBVZEM4JMEP3","transaction_id":"PAY01J67CQQH5904WDBVZEM4JMEP3",
                 "case_id":"1234567890","status":"in_process","references":[null]}]},
             "description":"Smartphone",
             "items":[{"title":"Smartphone","unit_price":"24.50","quantity":1,"description":"Smartphone",
               "external_code":"1234","picture_url":"https://http2.mlstatic.com/x.png","category_id":"MLB1055",
               "type":"MLB1055","warranty":"true","event_date":"2014-06-28T16:53:03.176-04:00"}],
             "expiration_time":"PT2H","client_token":"QWERTY12345.ASDFG67890",
             "config":{"payment_method":{"default_type":"credit_card","installments_cost":"seller",
               "installments":{"interest_free":{"type":null,"values":null},"available":{"type":null}}}}}""";

    @Test
    void getCallsOrderPathWithBearer() {
        status = 200;
        responseBody = GET_DOC_RESPONSE;

        gateway("APP_USR-test-token").get(new OrderId("ORD01J49MMW3SSBK5PSV3DFR32959"));

        assertEquals("GET", receivedMethod.get());
        assertEquals("/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959", receivedPath.get());
        assertNull(receivedQuery.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertNull(receivedHeaders.get("x-idempotency-key"));
    }

    @Test
    void getReadsDocumentationResponse() {
        status = 200;
        responseBody = GET_DOC_RESPONSE;

        OrderDetails details = gateway("token").get(new OrderId("ORD01J49MMW3SSBK5PSV3DFR32959"));

        Order order = details.order();
        assertEquals("ORD01J49MMW3SSBK5PSV3DFR32959", order.id());
        assertEquals("processed", order.status());
        assertEquals(new BigDecimal("50.00"), order.totalPaidAmount());
        assertEquals("QWERTY12345.ASDFG67890", order.clientToken());
        assertEquals("12345", details.userId());
        assertEquals("SPONSOR1", details.integrationData().sponsorId());

        Order.Payment payment = order.payments().getFirst();
        assertEquals(new BigDecimal("47.28"), payment.paidAmount());
        assertEquals("01JEVQM899NWSQC4FYWWW7KTF9", payment.referenceId());
        assertNull(payment.paymentMethod().id());

        OrderDetails.Chargeback chargeback = details.chargebacks().getFirst();
        assertEquals("PAY01J67CQQH5904WDBVZEM4JMEP3", chargeback.transactionId());
        assertEquals("in_process", chargeback.status());
        assertTrue(chargeback.references().isEmpty(), "referências nulas são ignoradas");

        OrderDetails.Item item = details.items().getFirst();
        assertEquals(new BigDecimal("24.50"), item.unitPrice());
        assertEquals(Boolean.TRUE, item.warranty(), "warranty chega como texto \"true\" no exemplo");

        assertEquals("credit_card", details.paymentConfig().defaultType());
        assertEquals("seller", details.paymentConfig().installmentsCost());
        assertTrue(details.paymentConfig().interestFreeValues().isEmpty());
    }

    @Test
    void getTranslatesOrderNotFound() {
        status = 404;
        responseBody = """
                {"errors":[{"code":"order_not_found"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").get(new OrderId("ORD404")));

        assertEquals(404, ex.getStatus());
        assertEquals("order_not_found", ex.getCode());
        assertTrue(ex.getMessage().contains("não encontrada"), ex.getMessage());
    }

    @Test
    void getRejectedTokenBecomes502() {
        status = 403;
        responseBody = """
                {"errors":[{"code":"forbidden"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").get(new OrderId("ORD1")));
        assertEquals(502, ex.getStatus());
    }

    @Test
    void getFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(null).get(new OrderId("ORD1")));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- POST /v1/orders/{id}/process ----------

    @Test
    void processPostsWithoutBodyWithIdempotencyKey() {
        status = 200;
        responseBody = GET_DOC_RESPONSE;

        OrderDetails details = gateway("APP_USR-test-token").process(new OrderId("ORD01J49MMW3SSBK5PSV3DFR32959"), KEY);

        assertEquals("POST", receivedMethod.get());
        assertEquals("/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/process", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertEquals("", receivedBody.get(), "o processamento não tem corpo");
        assertEquals("processed", details.order().status());
        assertEquals("12345", details.userId());
    }

    @Test
    void processTranslatesInvalidOrderMode() {
        status = 400;
        responseBody = """
                {"errors":[{"code":"invalid_order_mode_for_operation"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").process(new OrderId("ORD1"), KEY));

        assertEquals(400, ex.getStatus());
        assertEquals("invalid_order_mode_for_operation", ex.getCode());
        assertTrue(ex.getMessage().contains("manual"), ex.getMessage());
    }

    @Test
    void processKeepsPaymentFailureStatus() {
        status = 402;
        responseBody = """
                {"errors":[{"code":"failed","message":"Order was created but some transaction failed"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").process(new OrderId("ORD1"), KEY));
        assertEquals(402, ex.getStatus());
        assertNotNull(ex.getDetails());
    }

    @Test
    void processFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(" ").process(new OrderId("ORD1"), KEY));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- POST /v1/orders/{id}/cancel ----------

    private static final String CANCEL_DOC_RESPONSE = """
            {"id":"ORD01J49MMW3SSBK5PSV3DFR32959","processing_mode":"automatic","external_reference":"ext_ref_1234",
             "total_amount":"50.00","user_id":"12345","created_date":"2024-08-26T13:06:51.045317772Z",
             "last_updated_date":"2024-08-26T13:06:51.045317772Z","country_code":"BRA","type":"online",
             "status":"canceled","status_detail":"canceled_transaction","capture_mode":"automatic",
             "transactions":{"payments":[{"id":"PAY01J67CQQH5904WDBVZEM4JMEP3","amount":"24.50",
               "reference_id":"01JEVQM899NWSQC4FYWWW7KTF9","status":"canceled","status_detail":"canceled_transaction",
               "expiration_time":"P3Y6M4DT12H30M5S","payment_method":{"id":null,"type":null,"token":null,
               "installments":null,"installment_amount":null,"statement_descriptor":null}}]},
             "description":"Smartphone",
             "items":[{"title":"Smartphone","unit_price":"24.50","quantity":1,"description":"Smartphone",
               "external_code":"1234","category_id":"MLB1055","type":"MLB1055","warranty":"true",
               "event_date":"2014-06-28T16:53:03.176-04:00"}]}""";

    @Test
    void cancelPostsWithoutBodyWithIdempotencyKey() {
        status = 200;
        responseBody = CANCEL_DOC_RESPONSE;

        OrderDetails details = gateway("APP_USR-test-token").cancel(new OrderId("ORD01J49MMW3SSBK5PSV3DFR32959"), KEY);

        assertEquals("POST", receivedMethod.get());
        assertEquals("/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/cancel", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertEquals("", receivedBody.get(), "o cancelamento não tem corpo");
        assertEquals("canceled", details.order().status());
        assertEquals("canceled_transaction", details.order().statusDetail());
        assertEquals("canceled", details.order().payments().get(0).status());
        assertEquals(1, details.items().size());
    }

    @Test
    void cancelTranslatesStatusConflict() {
        status = 409;
        responseBody = """
                {"errors":[{"code":"cannot_cancel_order"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").cancel(new OrderId("ORD1"), KEY));

        assertEquals(409, ex.getStatus());
        assertEquals("cannot_cancel_order", ex.getCode());
        assertTrue(ex.getMessage().contains("action_required"), ex.getMessage());
    }

    @Test
    void cancelTranslatesAlreadyCanceled() {
        status = 409;
        responseBody = """
                {"errors":[{"code":"order_already_canceled"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").cancel(new OrderId("ORD1"), KEY));

        assertEquals(409, ex.getStatus());
        assertEquals("order_already_canceled", ex.getCode());
    }

    @Test
    void cancelFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(" ").cancel(new OrderId("ORD1"), KEY));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- POST /v1/orders/{id}/capture ----------

    private static final String CAPTURE_DOC_RESPONSE = """
            {"id":"ORD01J49MMW3SSBK5PSV3DFR32959","status":"processed","status_detail":"accredited",
             "transactions":{"payments":[{"id":"PAY01J49MMW3SSBK5PSV3DFR32959","amount":"24.50",
               "status":"processed","status_detail":"accredited","reference_id":"01JEVQM899NWSQC4FYWWW7KTF9"}]}}""";

    @Test
    void capturePostsWithoutBodyWithIdempotencyKey() {
        status = 200;
        responseBody = CAPTURE_DOC_RESPONSE;

        OrderDetails details = gateway("APP_USR-test-token").capture(new OrderId("ORD01J49MMW3SSBK5PSV3DFR32959"), KEY);

        assertEquals("POST", receivedMethod.get());
        assertEquals("/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/capture", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertEquals("", receivedBody.get(), "a captura não tem corpo");
        assertEquals("processed", details.order().status());
        assertEquals("accredited", details.order().statusDetail());
        assertEquals(1, details.order().payments().size());
        assertEquals("processed", details.order().payments().get(0).status());
        assertEquals(new BigDecimal("24.50"), details.order().payments().get(0).amount());
    }

    @Test
    void captureTranslatesStatusConflict() {
        status = 409;
        responseBody = """
                {"errors":[{"code":"cannot_capture_order"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").capture(new OrderId("ORD1"), KEY));

        assertEquals(409, ex.getStatus());
        assertEquals("cannot_capture_order", ex.getCode());
        assertTrue(ex.getMessage().contains("waiting_capture"), ex.getMessage());
    }

    @Test
    void captureKeepsPaymentFailureStatus() {
        status = 402;
        responseBody = """
                {"errors":[{"code":"failed","message":"Order was created but some transaction failed"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").capture(new OrderId("ORD1"), KEY));
        assertEquals(402, ex.getStatus());
    }

    @Test
    void captureFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(" ").capture(new OrderId("ORD1"), KEY));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- POST /v1/orders/{id}/refund ----------

    private static final String REFUND_DOC_RESPONSE = """
            {"id":"ORD01J49MMW3SSBK5PSV3DFR32959","status":"processed","status_detail":"refunded",
             "transactions":{"refunds":[{"id":"REF01J49MMW3SSBK5PSV3DFR32959",
               "transaction_id":"PAY01JEVQM06WDW16MAQ8B5SC0MSC","reference_id":"01JEVQM899NWSQC4FYWWW7KTF9",
               "amount":"24.50","status":"processed","e2e_id":"PIXE18236120202509281610s04cf5a1234"}]}}""";

    @Test
    void partialRefundSendsTransactionAndAmount() {
        status = 201;
        responseBody = REFUND_DOC_RESPONSE;
        RefundRequest request = new RefundRequest(List.of(
                new RefundRequest.Item(new TransactionId("PAY01J67CQQH5904WDBVZEM4JMEP3"), new BigDecimal("24.5"))));

        OrderRefund refund = gateway("APP_USR-test-token").refund(new OrderId("ORD01J49MMW3SSBK5PSV3DFR32959"), request, KEY);

        assertEquals("POST", receivedMethod.get());
        assertEquals("/v1/orders/ORD01J49MMW3SSBK5PSV3DFR32959/refund", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertEquals("{\"transactions\":[{\"id\":\"PAY01J67CQQH5904WDBVZEM4JMEP3\",\"amount\":\"24.50\"}]}",
                receivedBody.get());
        assertEquals("processed", refund.status());
        assertEquals("refunded", refund.statusDetail());
        OrderRefund.Refund created = refund.refunds().get(0);
        assertEquals("REF01J49MMW3SSBK5PSV3DFR32959", created.id());
        assertEquals("PAY01JEVQM06WDW16MAQ8B5SC0MSC", created.transactionId());
        assertEquals(new BigDecimal("24.50"), created.amount());
        assertEquals("PIXE18236120202509281610s04cf5a1234", created.e2eId());
    }

    @Test
    void fullRefundSendsNoBody() {
        status = 201;
        responseBody = """
                {"id":"ORD1","status":"refunded","status_detail":"refunded","transactions":{"refunds":[null]}}""";

        OrderRefund refund = gateway("token").refund(new OrderId("ORD1"), RefundRequest.full(), KEY);

        assertEquals("/v1/orders/ORD1/refund", receivedPath.get());
        assertEquals("", receivedBody.get(), "o reembolso total não tem corpo");
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertEquals("refunded", refund.status());
        assertTrue(refund.refunds().isEmpty());
    }

    @Test
    void refundTranslatesAmountExceeds() {
        status = 400;
        responseBody = """
                {"errors":[{"code":"refund_amount_exceeds"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").refund(new OrderId("ORD1"), RefundRequest.full(), KEY));

        assertEquals(400, ex.getStatus());
        assertEquals("refund_amount_exceeds", ex.getCode());
        assertTrue(ex.getMessage().contains("disponível"), ex.getMessage());
    }

    @Test
    void refundTranslatesAlreadyRefunded() {
        status = 409;
        responseBody = """
                {"errors":[{"code":"order_already_refunded"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").refund(new OrderId("ORD1"), RefundRequest.full(), KEY));

        assertEquals(409, ex.getStatus());
        assertEquals("order_already_refunded", ex.getCode());
    }

    @Test
    void refundFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(" ").refund(new OrderId("ORD1"), RefundRequest.full(), KEY));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- POST /v1/orders/{id}/transactions ----------

    @Test
    void addTransactionsSendsPaymentsInMercadoPagoFormat() {
        responseBody = """
                {"payments":[{"id":"PAY01J49MMW3SSBK5PSV3DFR32959","amount":"24.50",
                  "date_of_expiration":"2027-12-31T10:00:00.000-04:00","status":"created","status_detail":"created",
                  "payment_method":{"id":"visa","type":"credit_card","token":"12345","installments":1,
                    "installment_amount":"8.30","statement_descriptor":"My Store"}}]}""";

        List<Order.Payment> payments = gateway("APP_USR-test-token").addTransactions(
                new OrderId("ORD01"), new NewTransactions(List.of(card("24.50"))), KEY);

        assertEquals("POST", receivedMethod.get());
        assertEquals("/v1/orders/ORD01/transactions", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertTrue(receivedHeaders.get("content-type").startsWith("application/json"));
        assertEquals("{\"payments\":[{\"amount\":\"24.50\",\"payment_method\":{\"id\":\"visa\",\"type\":\"credit_card\","
                + "\"token\":\"" + CARD_TOKEN + "\",\"installments\":1,\"statement_descriptor\":\"LOJA\"}}]}", receivedBody.get());

        assertEquals(1, payments.size());
        Order.Payment payment = payments.getFirst();
        assertEquals("PAY01J49MMW3SSBK5PSV3DFR32959", payment.id());
        assertEquals("created", payment.status());
        assertEquals(new BigDecimal("8.30"), payment.paymentMethod().installmentAmount());
        assertEquals("2027-12-31T10:00:00.000-04:00", payment.dateOfExpiration());
    }

    @Test
    void addTransactionsTranslatesExceededNumberOfTransactions() {
        status = 400;
        responseBody = """
                {"errors":[{"code":"exceeded_number_of_transactions"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").addTransactions(new OrderId("ORD1"), new NewTransactions(List.of(pix("10"))), KEY));

        assertEquals(400, ex.getStatus());
        assertEquals("exceeded_number_of_transactions", ex.getCode());
        assertTrue(ex.getMessage().contains("no máximo uma transação"), ex.getMessage());
    }

    @Test
    void addTransactionsFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(null).addTransactions(new OrderId("ORD1"), new NewTransactions(List.of(pix("10"))), KEY));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- PUT /v1/orders/{order_id}/transactions/{transaction_id} ----------

    @Test
    void updateTransactionSendsOnlyChangedFields() {
        status = 200;
        responseBody = """
                {"payment_method":{"id":"visa","type":"credit_card","token":"12345","installments":6,
                  "installment_amount":"8.30","statement_descriptor":"My Store"}}""";

        Order.MethodDetails method = gateway("APP_USR-test-token").updateTransaction(new OrderId("ORD01"),
                new TransactionId("PAY01"), new PaymentMethodUpdate(null, null, null, 6, null), KEY);

        assertEquals("PUT", receivedMethod.get());
        assertEquals("/v1/orders/ORD01/transactions/PAY01", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertEquals("key-123", receivedHeaders.get("x-idempotency-key"));
        assertEquals("{\"payment_method\":{\"installments\":6}}", receivedBody.get());

        assertEquals("visa", method.id());
        assertEquals(6, method.installments());
        assertEquals(new BigDecimal("8.30"), method.installmentAmount());
        assertEquals("My Store", method.statementDescriptor());
    }

    @Test
    void updateTransactionSendsFullCardData() {
        status = 200;
        responseBody = "{\"payment_method\":{\"id\":\"master\"}}";

        gateway("token").updateTransaction(new OrderId("ORD01"), new TransactionId("PAY01"),
                new PaymentMethodUpdate("master", PaymentMethodType.CREDIT_CARD, CARD_TOKEN, 3, "Loja"), KEY);

        assertEquals("{\"payment_method\":{\"id\":\"master\",\"type\":\"credit_card\",\"token\":\"" + CARD_TOKEN
                + "\",\"installments\":3,\"statement_descriptor\":\"Loja\"}}", receivedBody.get());
    }

    @Test
    void updateTransactionTranslatesInvalidTransactionId() {
        status = 400;
        responseBody = """
                {"errors":[{"code":"invalid_transaction_id"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").updateTransaction(new OrderId("ORD1"), new TransactionId("PAY1"),
                        new PaymentMethodUpdate(null, null, null, 2, null), KEY));
        assertEquals(400, ex.getStatus());
        assertEquals("invalid_transaction_id", ex.getCode());
        assertTrue(ex.getMessage().contains("transação"), ex.getMessage());
    }

    @Test
    void updateTransactionFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(null).updateTransaction(new OrderId("ORD1"), new TransactionId("PAY1"),
                        new PaymentMethodUpdate(null, null, null, 2, null), KEY));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }

    // ---------- DELETE /v1/orders/{order_id}/transactions/{transaction_id} ----------

    @Test
    void deleteTransactionCallsPathAndAccepts204() {
        status = 204;
        responseBody = "";

        assertDoesNotThrow(() -> gateway("APP_USR-test-token").deleteTransaction(new OrderId("ORD01"), new TransactionId("PAY01")));

        assertEquals("DELETE", receivedMethod.get());
        assertEquals("/v1/orders/ORD01/transactions/PAY01", receivedPath.get());
        assertEquals("Bearer APP_USR-test-token", receivedHeaders.get("authorization"));
        assertNull(receivedHeaders.get("x-idempotency-key"), "a documentação não pede chave de idempotência");
        assertEquals("", receivedBody.get());
    }

    @Test
    void deleteTransactionTranslatesOrderNotFound() {
        status = 404;
        responseBody = """
                {"errors":[{"code":"order_not_found"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").deleteTransaction(new OrderId("ORD404"), new TransactionId("PAY1")));
        assertEquals(404, ex.getStatus());
        assertEquals("order_not_found", ex.getCode());
    }

    @Test
    void deleteTransactionTranslatesInvalidTransactionId() {
        status = 400;
        responseBody = """
                {"errors":[{"code":"invalid_transaction_id"}]}""";

        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway("token").deleteTransaction(new OrderId("ORD1"), new TransactionId("PAYX")));
        assertEquals("invalid_transaction_id", ex.getCode());
        assertTrue(ex.getMessage().contains("transação"), ex.getMessage());
    }

    @Test
    void deleteTransactionFailsClearlyWithoutAccessToken() {
        PaymentProviderException ex = assertThrows(PaymentProviderException.class,
                () -> gateway(" ").deleteTransaction(new OrderId("ORD1"), new TransactionId("PAY1")));
        assertEquals("missing_access_token", ex.getCode());
        assertNull(receivedMethod.get(), "não deve chamar o Mercado Pago");
    }
}
