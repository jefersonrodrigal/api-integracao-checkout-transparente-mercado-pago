package io.github.jefersonrodrigal.checkouttransparente;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper.MpOrderMapper;
import io.github.jefersonrodrigal.checkouttransparente.presentation.mappers.OrderDtoMapper;
import io.github.jefersonrodrigal.checkouttransparente.presentation.request.CreateOrderRequestDTO;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Compara o formato da order com o exemplo da referência do POST /v1/orders. */
class OrderDocExampleTest {

    private static final JsonMapper STRICT = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private static JsonNode example() throws Exception {
        try (InputStream in = OrderDocExampleTest.class.getResourceAsStream("/orders/doc-example-request.json")) {
            return STRICT.readTree(in);
        }
    }

    @Test
    void requestDtoReadsEveryFieldOfTheExample() throws Exception {
        JsonNode example = example();
        CreateOrderRequestDTO dto = STRICT.treeToValue(example, CreateOrderRequestDTO.class);
        assertEquals(example, STRICT.valueToTree(dto), "o DTO perdeu ou renomeou campos do exemplo");
    }

    @Test
    void payloadSentToMercadoPagoMatchesTheExample() throws Exception {
        // O exemplo da documentação viola as próprias regras; corrigimos só esses 3 valores:
        ObjectNode valid = (ObjectNode) example();
        valid.put("total_amount", "24.50");          // deve ser igual à soma dos pagamentos
        valid.remove("expiration_time");             // proibido em processing_mode = automatic
        ((ObjectNode) valid.at("/transactions/payments/0/payment_method"))
                .put("token", "a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4"); // token de cartão: 32-33 caracteres

        CreateOrderRequestDTO dto = STRICT.treeToValue(valid, CreateOrderRequestDTO.class);
        JsonNode sent = STRICT.valueToTree(MpOrderMapper.toPayload(OrderDtoMapper.toDomain(dto)));

        assertEquals(valid, sent, "o corpo enviado ao Mercado Pago difere do exemplo");
    }

    @Test
    void literalExampleBreaksTheDocumentedRules() throws Exception {
        CreateOrderRequestDTO dto = STRICT.treeToValue(example(), CreateOrderRequestDTO.class);
        var ex = assertThrows(InvalidOrderException.class, () -> OrderDtoMapper.toDomain(dto));
        System.out.println("Exemplo literal recusado: " + ex.getMessage());
    }
}
