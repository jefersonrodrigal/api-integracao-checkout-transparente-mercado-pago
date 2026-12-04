package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Order a ser criada no Mercado Pago (POST /v1/orders), com as regras da documentação:
 * <ul>
 *   <li>type: apenas "online" (padrão);</li>
 *   <li>processing_mode automatic (padrão): pagamentos obrigatórios e expiration_time da order proibido;
 *       manual: sem pagamentos (adicionados depois);</li>
 *   <li>total_amount igual à soma dos pagamentos;</li>
 *   <li>external_reference: até 64 caracteres, letras, números, "-" e "_"; obrigatório para Pix;</li>
 *   <li>payer.email: obrigatório para Pix e boleto.</li>
 * </ul>
 */
public record NewOrder(
        String type,
        String externalReference,
        BigDecimal totalAmount,
        ProcessingMode processingMode,
        CaptureMode captureMode,
        String expirationTime,
        String description,
        Payer payer,
        Address shipmentAddress,
        List<PaymentRequest> payments,
        List<OrderItem> items,
        IntegrationData integrationData,
        OrderConfig config) {

    public static final String ONLINE = "online";

    public NewOrder {
        type = Checks.isBlank(type) ? ONLINE : type;
        Checks.require(ONLINE.equals(type), "type inválido. Valor aceito: online");
        processingMode = processingMode == null ? ProcessingMode.AUTOMATIC : processingMode;

        Checks.require(Checks.isBlank(externalReference) || externalReference.matches("[A-Za-z0-9_-]{1,64}"),
                "external_reference aceita até 64 caracteres: letras, números, '-' e '_'");
        payments = copy(payments, "transactions.payments");
        items = copy(items, "items");

        if (processingMode == ProcessingMode.AUTOMATIC) {
            Checks.require(!payments.isEmpty(),
                    "transactions.payments é obrigatório quando processing_mode = automatic");
            Checks.require(Checks.isBlank(expirationTime),
                    "expiration_time da order só pode ser enviado quando processing_mode = manual");
        } else {
            Checks.require(payments.isEmpty(),
                    "transactions.payments deve ficar vazio quando processing_mode = manual");
        }

        if (!payments.isEmpty()) {
            Checks.require(totalAmount != null, "total_amount é obrigatório");
            BigDecimal sum = payments.stream().map(PaymentRequest::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
            Checks.require(sum.compareTo(totalAmount) == 0,
                    "total_amount (" + Amounts.format(totalAmount) + ") deve ser igual à soma de transactions.payments[].amount ("
                            + Amounts.format(sum) + ")");
        }

        for (PaymentRequest payment : payments) {
            PaymentMethod method = payment.paymentMethod();
            if (method.isPix() || method.isBoleto()) {
                Checks.require(payer != null && !Checks.isBlank(payer.email()),
                        "payer.email é obrigatório para pagamentos com " + method.id());
            }
            if (method.isPix()) {
                Checks.requireText(externalReference, "external_reference");
            }
        }
    }

    private static <T> List<T> copy(List<T> list, String field) {
        if (list == null) {
            return List.of();
        }
        Checks.require(list.stream().allMatch(Objects::nonNull), field + " não pode conter itens nulos");
        return List.copyOf(list);
    }
}
