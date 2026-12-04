package io.github.jefersonrodrigal.checkouttransparente.presentation.docs;

import io.github.jefersonrodrigal.checkouttransparente.presentation.response.ErrorResponseDTO;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Personaliza a especificação OpenAPI exibida no Swagger UI (/api/v1/docs): título, descrição, grupos na ordem do
 * fluxo e as respostas de erro padronizadas desta API em todas as operações.
 */
@Configuration
public class OpenApiConfig {

    private static final String ERROR_SCHEMA = "ErrorResponseDTO";
    private static final String AUTH_PATH = "/api/v1/auth";

    /** Ordem das rotas no Swagger UI, seguindo o fluxo de uso. Rotas fora da lista vão para o fim. */
    static final List<String> PATH_ORDER = List.of(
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
            "/api/v1/identification-types");

    private static final String DESCRIPTION = """
            Integração com a API do [Mercado Pago](https://www.mercadopago.com.br/developers/pt/docs) para **Checkout API via Orders**.

            **Como usar**
            1. Configure o Access Token do servidor na variável `MP_ACCESS_TOKEN` (ou no arquivo `.env`). As rotas de orders, \
            meios de pagamento e tipos de documento usam esse token; o cliente desta API não envia credenciais.
            2. Consulte **Meios de pagamento** e **Tipos de documento** para montar o checkout.
            3. Crie a order em **Orders**. Em modo `manual`: adicione a transação, ajuste se preciso e processe. \
            Depois: capture, cancele ou reembolse conforme o status.

            **Idempotência:** as rotas de escrita aceitam `X-Idempotency-Key` (1 a 128 caracteres). Se omitido, a API gera um \
            UUID e devolve no mesmo header da resposta; reenvie a mesma chave para repetir com segurança.

            **Erros:** todas as rotas usam o mesmo formato (`message`, `error`, `status`, `cause`). Erros de validação desta API \
            voltam como `400 invalid_request` sem chamar o Mercado Pago; erros do Mercado Pago mantêm o status e o código \
            originais, exceto credencial do servidor recusada (`502 provider_authentication_failed`).
            """;

    @Bean
    public OpenAPI mercadoPagoOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mercado Pago API")
                        .version("v1")
                        .description(DESCRIPTION))
                .externalDocs(new ExternalDocumentation()
                        .description("Referência da Checkout API (Orders) do Mercado Pago")
                        .url("https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/create-order/post"))
                .tags(List.of(
                        new Tag().name(ApiTags.AUTH)
                                .description("Criação e renovação de Access Tokens OAuth com as credenciais enviadas no corpo."),
                        new Tag().name(ApiTags.ORDERS)
                                .description("Ciclo de vida das orders: criar, consultar, buscar, transações, processar, "
                                        + "capturar, cancelar e reembolsar."),
                        new Tag().name(ApiTags.PAYMENT_METHODS)
                                .description("Meios de pagamento disponíveis para a conta, com limites e regras do cartão."),
                        new Tag().name(ApiTags.IDENTIFICATION_TYPES)
                                .description("Tipos de documento aceitos no país da conta (ex.: CPF e CNPJ).")));
    }

    /** Reordena as rotas conforme {@link #PATH_ORDER} (sem operations-sorter, o Swagger UI segue a ordem da especificação). */
    @Bean
    public OpenApiCustomizer flowOrder() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            Paths ordered = new Paths();
            openApi.getPaths().entrySet().stream()
                    .sorted(Comparator.comparingInt(e -> {
                        int index = PATH_ORDER.indexOf(e.getKey());
                        return index < 0 ? Integer.MAX_VALUE : index;
                    }))
                    .forEachOrdered(e -> ordered.addPathItem(e.getKey(), e.getValue()));
            openApi.setPaths(ordered);
        };
    }

    /**
     * Acrescenta a cada operação as respostas de erro que o GlobalExceptionHandler pode devolver, todas no formato
     * ErrorResponseDTO. Respostas já declaradas no controller são mantidas.
     */
    @Bean
    public OpenApiCustomizer standardErrorResponses() {
        return openApi -> {
            Components components = openApi.getComponents() == null ? new Components() : openApi.getComponents();
            openApi.setComponents(components);
            var resolved = ModelConverters.getInstance().resolveAsResolvedSchema(new AnnotatedType(ErrorResponseDTO.class));
            components.addSchemas(ERROR_SCHEMA, resolved.schema);
            if (resolved.referencedSchemas != null) {
                resolved.referencedSchemas.forEach(components::addSchemas);
            }

            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) -> {
                add(operation, "400", "Requisição inválida (validação desta API ou do Mercado Pago)",
                        "invalid_request", "id da order inválido: use o id devolvido na criação");
                if (path.contains("{id}")) {
                    add(operation, "404", "Order não encontrada", "order_not_found",
                            "Order não encontrada. Confira o id devolvido na criação.");
                }
                if (hasIdempotencyHeader(operation)) {
                    add(operation, "409", "Conflito de status ou chave de idempotência já usada",
                            "idempotency_key_already_used", "Este X-Idempotency-Key já foi usado. Envie um novo valor.");
                }
                if (path.startsWith(AUTH_PATH)) {
                    // /auth usa as credenciais do corpo, não o MP_ACCESS_TOKEN: erros do Mercado Pago passam como vieram
                    add(operation, "503", "Falha de comunicação com o Mercado Pago", "service_unavailable",
                            "Falha ao comunicar com o Mercado Pago: connect timed out");
                    return;
                }
                add(operation, "500", "Access Token do servidor não configurado ou erro interno",
                        "missing_access_token",
                        "Access Token do Mercado Pago não configurado. Defina a variável de ambiente MP_ACCESS_TOKEN.");
                add(operation, "502", "O Mercado Pago recusou a credencial do servidor ou respondeu sem corpo",
                        "provider_authentication_failed",
                        "O Mercado Pago recusou a credencial configurada no servidor (HTTP 401). Verifique o MP_ACCESS_TOKEN.");
                add(operation, "503", "Falha de comunicação com o Mercado Pago", "service_unavailable",
                        "Falha ao comunicar com o Mercado Pago: connect timed out");
            }));
        };
    }

    private static boolean hasIdempotencyHeader(Operation operation) {
        return operation.getParameters() != null && operation.getParameters().stream()
                .anyMatch(p -> "header".equals(p.getIn()) && "X-Idempotency-Key".equalsIgnoreCase(p.getName()));
    }

    private static void add(Operation operation, String status, String description, String error, String message) {
        ApiResponses responses = operation.getResponses() == null ? new ApiResponses() : operation.getResponses();
        operation.setResponses(responses);
        if (responses.containsKey(status)) {
            return;
        }
        Map<String, Object> example = new LinkedHashMap<>();
        example.put("message", message);
        example.put("error", error);
        example.put("status", Integer.parseInt(status));
        responses.addApiResponse(status, new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/" + ERROR_SCHEMA))
                        .example(example))));
    }
}
