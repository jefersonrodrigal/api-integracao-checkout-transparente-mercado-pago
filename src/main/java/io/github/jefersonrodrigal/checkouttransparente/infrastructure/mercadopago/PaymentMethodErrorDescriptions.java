package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import java.util.Map;

/**
 * Descrições dos códigos de erro do GET /v1/payment_methods, conforme a referência:
 * https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/payment-methods/get
 */
final class PaymentMethodErrorDescriptions {

    private static final Map<String, String> DESCRIPTIONS = Map.of(
            "1000", "As credenciais são obrigatórias.",
            "1001", "public_key não encontrada.",
            "unauthorized", "Credencial não autorizada.",
            "not_found", "Recurso não encontrado.");

    private PaymentMethodErrorDescriptions() {
    }

    static String describe(String errorCode) {
        return errorCode == null ? null : DESCRIPTIONS.get(errorCode);
    }
}
