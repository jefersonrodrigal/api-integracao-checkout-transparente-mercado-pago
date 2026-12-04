package io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.*;

import java.math.BigDecimal;
import java.util.List;

/** Objetos válidos para os testes, a partir dos exemplos da documentação. */
public final class OrderFixtures {

    public static final String CARD_TOKEN = "a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4"; // 32 caracteres

    private OrderFixtures() {
    }

    public static Payer payer(String email) {
        return new Payer(email, null, null, null, null, null, null);
    }

    public static PaymentRequest card(String amount) {
        return new PaymentRequest(new BigDecimal(amount),
                new PaymentMethod("visa", PaymentMethodType.CREDIT_CARD, CARD_TOKEN, 1, "LOJA"), null, null);
    }

    public static PaymentRequest pix(String amount) {
        return new PaymentRequest(new BigDecimal(amount),
                new PaymentMethod("pix", PaymentMethodType.BANK_TRANSFER, null, null, null), "P1D", null);
    }

    public static NewOrder order(String externalReference, String total, Payer payer, PaymentRequest... payments) {
        return new NewOrder(null, externalReference, total == null ? null : new BigDecimal(total), null, null, null,
                "Smartphone", payer, null, List.of(payments), null, null, null);
    }
}
