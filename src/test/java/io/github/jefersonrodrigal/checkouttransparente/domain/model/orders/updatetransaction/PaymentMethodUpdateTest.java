package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentMethodType;
import org.junit.jupiter.api.Test;

import static io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder.OrderFixtures.CARD_TOKEN;
import static org.junit.jupiter.api.Assertions.*;

class PaymentMethodUpdateTest {

    private static String error(Runnable action) {
        return assertThrows(InvalidOrderException.class, action::run).getMessage();
    }

    @Test
    void acceptsFullCardUpdate() {
        var update = new PaymentMethodUpdate("visa", PaymentMethodType.CREDIT_CARD, CARD_TOKEN, 3, "Minha Loja");
        assertEquals(3, update.installments());
    }

    @Test
    void acceptsPartialUpdateAndNormalizesBlanks() {
        var update = new PaymentMethodUpdate(" ", null, "", 6, null);
        assertNull(update.id());
        assertNull(update.token());
        assertEquals(6, update.installments());
    }

    @Test
    void requiresAtLeastOneField() {
        assertTrue(error(() -> new PaymentMethodUpdate(null, null, " ", null, ""))
                .startsWith("payment_method precisa de ao menos um campo"));
    }

    @Test
    void validatesFormats() {
        assertEquals("payment_method.token deve ter entre 32 e 33 caracteres",
                error(() -> new PaymentMethodUpdate(null, null, "12345", null, null)));
        assertEquals("payment_method.installments deve estar entre 1 e 36",
                error(() -> new PaymentMethodUpdate(null, null, null, 37, null)));
        assertTrue(error(() -> new PaymentMethodUpdate(null, null, null, null, "x".repeat(51))).contains("50"));
    }

    @Test
    void transactionIdRejectsCharactersThatWouldChangeTheUrl() {
        assertEquals("PAY01", new TransactionId(" PAY01 ").value());
        assertEquals("id da transação é obrigatório", error(() -> new TransactionId(null)));
        assertTrue(error(() -> new TransactionId("PAY/../x")).startsWith("id da transação inválido"));
    }
}
