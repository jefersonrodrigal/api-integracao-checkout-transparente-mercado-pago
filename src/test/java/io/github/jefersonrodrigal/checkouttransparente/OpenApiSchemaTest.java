package io.github.jefersonrodrigal.checkouttransparente;

import io.github.jefersonrodrigal.checkouttransparente.presentation.request.AddTransactionsRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.CreateOrderRequestDTO;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.UpdateTransactionRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.http.MediaType;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** O Swagger deve descrever request e response de orders com schemas próprios (sem nomes colidindo). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenApiSchemaTest {

    @LocalServerPort
    int port;

    private JsonNode schemas() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        return JsonMapper.builder().build().readTree(json).path("components").path("schemas");
    }

    private static List<String> fields(JsonNode schemas, String name) {
        List<String> names = new ArrayList<>();
        schemas.path(name).path("properties").propertyNames().forEach(names::add);
        return names;
    }

    @Test
    void requestPaymentMethodHasRequestFields() {
        List<String> fields = fields(schemas(), "OrderRequestPaymentMethod");
        assertTrue(fields.containsAll(List.of("id", "type", "token", "installments", "statement_descriptor")), fields.toString());
        assertFalse(fields.contains("qr_code"), fields.toString());
    }

    /** Os exemplos do Swagger para /orders existem e passam nas validações (DTO estrito + domínio). */
    @Test
    void orderExamplesArePublishedAndValid() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonMapper strict = JsonMapper.builder()
                .enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
        JsonNode examples = strict.readTree(json).path("paths").path("/api/v1/orders/create").path("post")
                .path("requestBody").path("content").path("application/json").path("examples");

        List<String> names = new ArrayList<>();
        examples.propertyNames().forEach(names::add);
        assertEquals(List.of("pix", "cartao", "boleto", "manual"), names);

        for (String name : names) {
            JsonNode value = examples.path(name).path("value");
            String body = value.isString() ? value.asString() : value.toString();
            var dto = strict.readValue(body,
                    CreateOrderRequestDTO.class);
            assertDoesNotThrow(() -> io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.OrderDtoMapper.toDomain(dto),
                    "exemplo " + name + " deve passar nas validações");
        }
    }

    /** Os exemplos de /orders/{id}/transactions existem e passam nas validações (DTO estrito + domínio). */
    @Test
    void transactionExamplesArePublishedAndValid() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonMapper strict = JsonMapper.builder()
                .enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
        JsonNode post = strict.readTree(json).path("paths").path("/api/v1/orders/{id}/transactions").path("post");
        JsonNode examples = post.path("requestBody").path("content").path("application/json").path("examples");

        List<String> names = new ArrayList<>();
        examples.propertyNames().forEach(names::add);
        assertEquals(List.of("pix", "cartao", "boleto"), names);
        for (String name : names) {
            JsonNode value = examples.path(name).path("value");
            String body = value.isString() ? value.asString() : value.toString();
            var dto = strict.readValue(body,
                    AddTransactionsRequestDTO.class);
            assertDoesNotThrow(() -> io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.OrderDtoMapper.toNewTransactions(dto),
                    "exemplo " + name + " deve passar nas validações");
        }
        assertTrue(fields(schemas(), "AddTransactionsPayment").containsAll(List.of("amount", "payment_method")));
        assertFalse(fields(schemas(), "AddTransactionsPayment").contains("expiration_time"));
    }

    /** Os exemplos do PUT de transação existem e passam nas validações (DTO estrito + domínio). */
    @Test
    void updateTransactionExamplesArePublishedAndValid() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonMapper strict = JsonMapper.builder()
                .enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
        JsonNode put = strict.readTree(json).path("paths").path("/api/v1/orders/{id}/transactions/{transactionId}").path("put");
        List<String> params = new ArrayList<>();
        put.path("parameters").forEach(p -> params.add(p.path("in").asString() + ":" + p.path("name").asString()));
        assertEquals(List.of("path:id", "path:transactionId", "header:X-Idempotency-Key"), params);

        JsonNode examples = put.path("requestBody").path("content").path("application/json").path("examples");
        List<String> names = new ArrayList<>();
        examples.propertyNames().forEach(names::add);
        assertEquals(List.of("cartao", "parcelas"), names);
        for (String name : names) {
            JsonNode value = examples.path(name).path("value");
            String body = value.isString() ? value.asString() : value.toString();
            var dto = strict.readValue(body,
                    UpdateTransactionRequestDTO.class);
            assertNotNull(io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.OrderDtoMapper.toPaymentMethodUpdate(dto),
                    "exemplo " + name + " deve passar nas validações");
        }
    }

    @Test
    void updateTransactionWithEmptyPaymentMethodIsRejectedLocally() {
        var response = RestClient.create().put()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD1/transactions/PAY1")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body("{\"payment_method\":{}}")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("ao menos um campo"), String.valueOf(response[1]));
    }

    @Test
    void deleteTransactionWithInvalidIdIsRejectedLocally() {
        var response = RestClient.create().delete()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD1/transactions/PAY%20X")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("id da transação inválido"), String.valueOf(response[1]));
    }

    @Test
    void deleteTransactionIsDocumentedAs204WithPathIds() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode delete = JsonMapper.builder().build().readTree(json)
                .path("paths").path("/api/v1/orders/{id}/transactions/{transactionId}").path("delete");
        List<String> params = new ArrayList<>();
        delete.path("parameters").forEach(p -> params.add(p.path("in").asString() + ":" + p.path("name").asString()));
        assertEquals(List.of("path:id", "path:transactionId"), params);
        assertTrue(delete.path("requestBody").isMissingNode(), "a remoção não tem corpo");
        assertFalse(delete.path("responses").path("204").isMissingNode(), delete.path("responses").toString());
    }

    @Test
    void addTransactionsWithTwoPaymentsIsRejectedLocally() {
        var response = RestClient.create().post()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD1/transactions")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body("""
                        {"payments":[{"amount":"10","payment_method":{"id":"pix","type":"bank_transfer"}},
                                     {"amount":"10","payment_method":{"id":"pix","type":"bank_transfer"}}]}""")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("no máximo 1"), String.valueOf(response[1]));
    }

    @Test
    void oauthRequestRequiresCredentialsInBody() {
        List<String> required = new ArrayList<>();
        schemas().path("CreateAndRefreshTokenRequestDTO").path("required").forEach(n -> required.add(n.asString()));
        assertTrue(required.containsAll(List.of("client_id", "client_secret", "grant_type")), required.toString());
    }

    @Test
    void oauthWithoutClientIdIsRejectedLocally() {
        var response = RestClient.create().post()
                .uri("http://localhost:" + port + "/api/v1/auth")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body("{\"client_secret\":\"x\",\"grant_type\":\"client_credentials\"}")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("client_id é obrigatório"), String.valueOf(response[1]));
    }

    private Object[] get(String pathAndQuery) {
        return RestClient.create().get()
                .uri("http://localhost:" + port + pathAndQuery)
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
    }

    @Test
    void processOrderWithInvalidIdIsRejectedLocally() {
        var response = RestClient.create().post()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD%20X/process")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("id da order inválido"), String.valueOf(response[1]));
    }

    @Test
    void processOrderIsDocumentedWithPathIdAndIdempotencyHeader() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode post = JsonMapper.builder().build().readTree(json)
                .path("paths").path("/api/v1/orders/{id}/process").path("post");
        List<String> params = new ArrayList<>();
        post.path("parameters").forEach(p -> params.add(p.path("in").asString() + ":" + p.path("name").asString()));
        assertEquals(List.of("path:id", "header:X-Idempotency-Key"), params);
        assertTrue(post.path("requestBody").isMissingNode(), "o processamento não tem corpo");
        assertEquals("#/components/schemas/OrderDetailsResponseDTO",
                post.path("responses").path("200").path("content").path("*/*").path("schema").path("$ref").asString());
    }

    @Test
    void cancelOrderWithInvalidIdIsRejectedLocally() {
        var response = RestClient.create().post()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD%20X/cancel")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("id da order inválido"), String.valueOf(response[1]));
    }

    @Test
    void cancelOrderIsDocumentedWithPathIdAndIdempotencyHeader() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode post = JsonMapper.builder().build().readTree(json)
                .path("paths").path("/api/v1/orders/{id}/cancel").path("post");
        List<String> params = new ArrayList<>();
        post.path("parameters").forEach(p -> params.add(p.path("in").asString() + ":" + p.path("name").asString()));
        assertEquals(List.of("path:id", "header:X-Idempotency-Key"), params);
        assertTrue(post.path("requestBody").isMissingNode(), "o cancelamento não tem corpo");
        assertEquals("#/components/schemas/OrderDetailsResponseDTO",
                post.path("responses").path("200").path("content").path("*/*").path("schema").path("$ref").asString());
    }

    @Test
    void captureOrderWithInvalidIdIsRejectedLocally() {
        var response = RestClient.create().post()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD%20X/capture")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("id da order inválido"), String.valueOf(response[1]));
    }

    @Test
    void captureOrderIsDocumentedWithPathIdAndIdempotencyHeader() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode post = JsonMapper.builder().build().readTree(json)
                .path("paths").path("/api/v1/orders/{id}/capture").path("post");
        List<String> params = new ArrayList<>();
        post.path("parameters").forEach(p -> params.add(p.path("in").asString() + ":" + p.path("name").asString()));
        assertEquals(List.of("path:id", "header:X-Idempotency-Key"), params);
        assertTrue(post.path("requestBody").isMissingNode(), "a captura não tem corpo");
        assertEquals("#/components/schemas/OrderDetailsResponseDTO",
                post.path("responses").path("200").path("content").path("*/*").path("schema").path("$ref").asString());
    }

    @Test
    void refundOrderWithInvalidIdIsRejectedLocally() {
        var response = RestClient.create().post()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD%20X/refund")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("id da order inválido"), String.valueOf(response[1]));
    }

    @Test
    void refundWithTwoTransactionsIsRejectedLocally() {
        var response = RestClient.create().post()
                .uri("http://localhost:" + port + "/api/v1/orders/ORD1/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"transactions":[{"id":"PAY1","amount":"1.00"},{"id":"PAY2","amount":"1.00"}]}""")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("no máximo 1"), String.valueOf(response[1]));
    }

    @Test
    void refundOrderIsDocumentedWithOptionalBodyAnd201() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode post = JsonMapper.builder().build().readTree(json)
                .path("paths").path("/api/v1/orders/{id}/refund").path("post");
        List<String> params = new ArrayList<>();
        post.path("parameters").forEach(p -> params.add(p.path("in").asString() + ":" + p.path("name").asString()));
        assertEquals(List.of("path:id", "header:X-Idempotency-Key"), params);
        assertFalse(post.path("requestBody").path("required").asBoolean(), "sem corpo = reembolso total");
        JsonNode examples = post.path("requestBody").path("content").path("application/json").path("examples");
        assertTrue(examples.has("parcial") && examples.has("total"), examples.toString());
        assertEquals("#/components/schemas/RefundResponseDTO",
                post.path("responses").path("201").path("content").path("*/*").path("schema").path("$ref").asString());
    }

    @Test
    void paymentMethodsIsDocumentedAsListOfPaymentMethods() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode root = JsonMapper.builder().build().readTree(json);
        JsonNode get = root.path("paths").path("/api/v1/payment-methods").path("get");
        assertTrue(get.path("parameters").isMissingNode() || get.path("parameters").isEmpty(), "sem parâmetros");
        JsonNode schema = get.path("responses").path("200").path("content").path("*/*").path("schema");
        assertEquals("array", schema.path("type").asString());
        assertEquals("#/components/schemas/PaymentMethodResponseDTO", schema.path("items").path("$ref").asString());
        JsonNode properties = root.path("components").path("schemas").path("PaymentMethodResponseDTO").path("properties");
        for (String field : List.of("payment_type_id", "min_allowed_amount", "settings", "financial_institutions", "processing_modes")) {
            assertTrue(properties.has(field), "falta " + field + " em " + properties);
        }
    }

    @Test
    void identificationTypesIsDocumentedAsListOfTypes() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode root = JsonMapper.builder().build().readTree(json);
        JsonNode get = root.path("paths").path("/api/v1/identification-types").path("get");
        assertTrue(get.path("parameters").isMissingNode() || get.path("parameters").isEmpty(), "sem parâmetros");
        JsonNode schema = get.path("responses").path("200").path("content").path("*/*").path("schema");
        assertEquals("array", schema.path("type").asString());
        assertEquals("#/components/schemas/IdentificationTypeResponseDTO", schema.path("items").path("$ref").asString());
        JsonNode properties = root.path("components").path("schemas").path("IdentificationTypeResponseDTO").path("properties");
        for (String field : List.of("id", "name", "type", "min_length", "max_length")) {
            assertTrue(properties.has(field), "falta " + field + " em " + properties);
        }
    }

    private JsonNode apiDocs() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        return JsonMapper.builder().build().readTree(json);
    }

    @Test
    void apiInfoAndTagsAreCustomized() {
        JsonNode root = apiDocs();
        assertEquals("Mercado Pago API", root.path("info").path("title").asString());
        assertEquals("v1", root.path("info").path("version").asString());
        assertTrue(root.path("info").path("description").asString().contains("X-Idempotency-Key"));
        List<String> tags = new ArrayList<>();
        root.path("tags").forEach(t -> tags.add(t.path("name").asString()));
        assertEquals(List.of("Autenticação", "Orders", "Meios de pagamento", "Tipos de documento"), tags);
    }

    @Test
    void everyOperationHasSummaryTagAndStandardErrors() {
        JsonNode paths = apiDocs().path("paths");
        List<String> problems = new ArrayList<>();
        paths.properties().forEach(path -> path.getValue().properties().forEach(op -> {
            String name = op.getKey().toUpperCase() + " " + path.getKey();
            JsonNode operation = op.getValue();
            if (operation.path("summary").asString().isBlank()) problems.add(name + ": sem summary");
            if (operation.path("tags").size() != 1) problems.add(name + ": tags " + operation.path("tags"));
            for (String status : List.of("400", "503")) {
                String ref = operation.path("responses").path(status).path("content").path("application/json")
                        .path("schema").path("$ref").asString();
                if (!"#/components/schemas/ErrorResponseDTO".equals(ref)) problems.add(name + ": sem erro " + status);
            }
            boolean auth = path.getKey().startsWith("/api/v1/auth");
            if (auth == operation.path("responses").has("502")) {
                problems.add(name + ": 502 " + (auth ? "não se aplica" : "faltando"));
            }
        }));
        assertTrue(problems.isEmpty(), String.join("\n", problems));
        assertTrue(paths.size() >= 10, "rotas documentadas: " + paths.size());
    }

    @Test
    void pathsFollowTheUsageFlow() {
        List<String> paths = new ArrayList<>();
        apiDocs().path("paths").properties().forEach(e -> paths.add(e.getKey()));
        assertEquals(List.of(
                "/api/v1/auth",
                "/api/v1/orders/create",
                "/api/v1/orders/search",
                "/api/v1/orders/{id}",
                "/api/v1/orders/{id}/transactions",
                "/api/v1/orders/{id}/transactions/{transactionId}",
                "/api/v1/orders/{id}/process",
                "/api/v1/orders/{id}/capture",
                "/api/v1/orders/{id}/cancel",
                "/api/v1/orders/{id}/refund",
                "/api/v1/payment-methods",
                "/api/v1/identification-types"), paths);
    }

    @Test
    void idempotentRoutesDocument409AndIdRoutesDocument404() {
        JsonNode paths = apiDocs().path("paths");
        JsonNode cancel = paths.path("/api/v1/orders/{id}/cancel").path("post").path("responses");
        assertTrue(cancel.has("404") && cancel.has("409"), cancel.toString());
        JsonNode search = paths.path("/api/v1/orders/search").path("get").path("responses");
        assertFalse(search.has("404") || search.has("409"), search.toString());
        assertEquals("Order não encontrada", paths.path("/api/v1/orders/{id}").path("get").path("responses")
                .path("404").path("description").asString());
    }

    /** Segue o redirecionamento de /api/v1/docs até a página do Swagger UI e devolve o caminho dela. */
    private String swaggerUiIndexPath() throws Exception {
        var client = java.net.http.HttpClient.newBuilder().followRedirects(java.net.http.HttpClient.Redirect.NEVER).build();
        var response = client.send(java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://localhost:" + port + "/api/v1/docs")).build(),
                java.net.http.HttpResponse.BodyHandlers.discarding());
        assertEquals(302, response.statusCode());
        String location = response.headers().firstValue("Location").orElseThrow();
        return java.net.URI.create(location).getPath();
    }

    @Test
    void swaggerPageHasCustomTitleAndTheme() throws Exception {
        String index = swaggerUiIndexPath();
        String html = RestClient.create().get()
                .uri("http://localhost:" + port + index)
                .retrieve().body(String.class);
        assertTrue(html.contains("<title>Mercado Pago API &middot; Documenta&ccedil;&atilde;o</title>"), html);
        assertTrue(html.contains("href=\"/swagger-theme.css\""), html);
        assertTrue(html.contains("lang=\"pt-BR\""), html);

        var css = RestClient.create().get()
                .uri("http://localhost:" + port + "/swagger-theme.css")
                .exchange((req, res) -> new Object[]{res.getStatusCode().value(), res.bodyTo(String.class)});
        assertEquals(200, css[0]);
        assertTrue(String.valueOf(css[1]).contains(".swagger-ui .topbar"));
    }

    @Test
    void swaggerInitializerKeepsSpringdocConfig() throws Exception {
        String index = swaggerUiIndexPath();
        String js = RestClient.create().get()
                .uri("http://localhost:" + port + index.replace("index.html", "swagger-initializer.js"))
                .retrieve().body(String.class);
        assertTrue(js.contains("/api/v1/doc-json"), js);
        assertTrue(js.matches("(?s).*\"filter\"\s*:\s*\"?true.*"), js);
        assertTrue(js.matches("(?s).*\"docExpansion\"\s*:\s*\"none\".*"), js);
    }

    @Test
    void getOrderWithInvalidIdIsRejectedLocally() {
        Object[] response = get("/api/v1/orders/ORD%20X");
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("id da order inválido"), String.valueOf(response[1]));
    }

    @Test
    void getOrderIsDocumentedWithPathIdAndDetailsSchema() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode root = JsonMapper.builder().build().readTree(json);
        JsonNode get = root.path("paths").path("/api/v1/orders/{id}").path("get");
        assertEquals("path", get.path("parameters").path(0).path("in").asString());
        assertEquals("id", get.path("parameters").path(0).path("name").asString());
        JsonNode schemas = root.path("components").path("schemas");
        assertTrue(fields(schemas, "OrderDetailsResponseDTO").containsAll(
                List.of("user_id", "integration_data", "items", "config", "transactions")));
        assertTrue(fields(schemas, "OrderDetailsTransactions").containsAll(List.of("payments", "chargebacks")));
    }

    @Test
    void searchWithoutBeginDateIsRejectedLocally() {
        Object[] response = get("/api/v1/orders/search?end_date=2026-12-04T00:00:00Z");
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("begin_date é obrigatório"), String.valueOf(response[1]));
    }

    @Test
    void searchWithNonNumericPageIsRejectedLocally() {
        Object[] response = get("/api/v1/orders/search?begin_date=2026-11-20T00:00:00Z"
                + "&end_date=2026-12-04T00:00:00Z&page=abc");
        assertEquals(400, response[0]);
        assertTrue(String.valueOf(response[1]).contains("page"), String.valueOf(response[1]));
    }

    @Test
    void searchIsDocumentedWithQueryParameters() {
        String json = RestClient.create().get()
                .uri("http://localhost:" + port + "/api/v1/doc-json")
                .retrieve().body(String.class);
        JsonNode get = JsonMapper.builder().build().readTree(json).path("paths").path("/api/v1/orders/search").path("get");
        List<String> params = new ArrayList<>();
        get.path("parameters").forEach(p -> params.add(p.path("name").asString()));
        assertEquals(List.of("begin_date", "end_date", "external_reference", "type", "status", "status_detail",
                "payment_method_id", "payment_method_type", "page", "page_size", "sort_by", "sort_order"), params);
        assertTrue(fields(schemas(), "OrderSearchResponseDTO").containsAll(List.of("data", "paging")));
    }

    @Test
    void responsePaymentHasResponseFields() {
        JsonNode schemas = schemas();
        assertTrue(fields(schemas, "OrderResponsePayment").containsAll(List.of("id", "status", "status_detail")));
        assertTrue(fields(schemas, "OrderResponsePaymentMethod").containsAll(List.of("qr_code", "digitable_line")));
        assertEquals("#/components/schemas/OrderResponseTransactions",
                schemas.path("OrderResponseDTO").path("properties").path("transactions").path("$ref").asString());
    }
}
