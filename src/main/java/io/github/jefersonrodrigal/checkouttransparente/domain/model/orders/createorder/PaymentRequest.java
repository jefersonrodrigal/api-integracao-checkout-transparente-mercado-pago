package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

import java.math.BigDecimal;

/**
 * Pagamento dentro da order.
 * expirationTime: duração ISO 8601 (ex.: P3D), só para Pix e boleto.
 */
public record PaymentRequest(
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String expirationTime,
        String dateOfExpiration) {

    public PaymentRequest {
        Checks.require(amount != null, "transactions.payments[].amount é obrigatório");
        Checks.require(amount.signum() > 0, "transactions.payments[].amount deve ser maior que zero");
        Checks.require(paymentMethod != null, "transactions.payments[].payment_method é obrigatório");
    }
}
