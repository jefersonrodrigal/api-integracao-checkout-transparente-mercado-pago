package io.github.jefersonrodrigal.checkouttransparente.presentation.docs;

/** Nomes dos grupos (tags) do Swagger, usados nos controllers e na ordem definida em {@link OpenApiConfig}. */
public final class ApiTags {

    public static final String AUTH = "Autenticação";
    public static final String ORDERS = "Orders";
    public static final String PAYMENT_METHODS = "Meios de pagamento";
    public static final String IDENTIFICATION_TYPES = "Tipos de documento";

    private ApiTags() {
    }
}
