package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import java.util.Map;

/**
 * Descrições dos códigos de erro do GET /v1/identification_types, conforme a referência:
 * https://www.mercadopago.com.br/developers/pt/reference/online-payments/checkout-api/identification-types/get
 */
final class IdentificationTypeErrorDescriptions {

    private static final Map<String, String> DESCRIPTIONS = Map.of(
            "1000", "As credenciais são obrigatórias.",
            "1001", "public_key não encontrada.",
            "1004", "Tipos de documento não encontrados.");

    private IdentificationTypeErrorDescriptions() {
    }

    static String describe(String errorCode) {
        return errorCode == null ? null : DESCRIPTIONS.get(errorCode);
    }
}
