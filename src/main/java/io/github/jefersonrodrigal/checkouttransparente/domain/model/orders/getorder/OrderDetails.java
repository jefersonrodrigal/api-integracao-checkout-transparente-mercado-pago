package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;

import java.math.BigDecimal;
import java.util.List;

/**
 * Order completa, como devolvida pelo GET /v1/orders/{id}: os dados comuns ({@link Order}, os mesmos da criação)
 * mais o que só a consulta traz. Os valores vêm do Mercado Pago e não são validados aqui.
 */
public record OrderDetails(
        Order order,
        String userId,
        Integration integrationData,
        List<Item> items,
        List<Chargeback> chargebacks,
        PaymentConfig paymentConfig) {

    public OrderDetails {
        items = items == null ? List.of() : List.copyOf(items);
        chargebacks = chargebacks == null ? List.of() : List.copyOf(chargebacks);
    }

    public record Integration(String applicationId, String integratorId, String platformId, String sponsorId) {
    }

    public record Item(
            String title,
            BigDecimal unitPrice,
            Integer quantity,
            String description,
            String externalCode,
            String pictureUrl,
            String categoryId,
            String type,
            Boolean warranty,
            String eventDate) {
    }

    /** Contestação (chargeback) de um pagamento da order. */
    public record Chargeback(String id, String transactionId, String caseId, String status, List<String> references) {

        public Chargeback {
            references = references == null ? List.of()
                    : references.stream().filter(r -> r != null).toList();
        }
    }

    /** config.payment_method: tipo padrão e regras de parcelamento. */
    public record PaymentConfig(
            String defaultType,
            String installmentsCost,
            String interestFreeType,
            List<String> interestFreeValues,
            String availableType) {

        public PaymentConfig {
            interestFreeValues = interestFreeValues == null ? List.of()
                    : interestFreeValues.stream().filter(v -> v != null).toList();
        }
    }
}
