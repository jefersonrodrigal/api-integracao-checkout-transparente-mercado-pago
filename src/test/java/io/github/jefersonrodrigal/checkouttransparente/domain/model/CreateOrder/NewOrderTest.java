package io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder.OrderFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class NewOrderTest {

    private static void assertRejected(String expectedMessagePart, Runnable action) {
        var ex = assertThrows(InvalidOrderException.class, action::run);
        assertTrue(ex.getMessage().contains(expectedMessagePart), ex.getMessage());
    }

    @Test
    void appliesDefaults() {
        NewOrder order = order("ref_1", "24.50", payer("a@b.com"), card("24.50"));
        assertEquals("online", order.type());
        assertEquals(ProcessingMode.AUTOMATIC, order.processingMode());
    }

    @Test
    void totalMustMatchSumOfPayments() {
        assertRejected("deve ser igual à soma", () -> order("ref_1", "50.00", null, card("24.50")));
        assertDoesNotThrow(() -> order("ref_1", "49.00", null, card("24.50"), card("24.50")));
    }

    @Test
    void automaticModeRequiresPaymentsAndForbidsOrderExpiration() {
        assertRejected("transactions.payments é obrigatório", () -> order("ref_1", "10.00", null));
        assertRejected("expiration_time da order", () -> new NewOrder(null, null, new BigDecimal("24.50"),
                ProcessingMode.AUTOMATIC, null, "PT2H", null, null, null, List.of(card("24.50")), null, null, null));
    }

    @Test
    void manualModeForbidsPayments() {
        assertDoesNotThrow(() -> new NewOrder(null, null, new BigDecimal("24.50"), ProcessingMode.MANUAL, null,
                "PT2H", null, null, null, null, null, null, null));
        assertRejected("deve ficar vazio", () -> new NewOrder(null, null, new BigDecimal("24.50"),
                ProcessingMode.MANUAL, null, null, null, null, null, List.of(card("24.50")), null, null, null));
    }

    @Test
    void pixRequiresEmailAndExternalReference() {
        assertRejected("payer.email é obrigatório", () -> order("ref_1", "10.00", null, pix("10.00")));
        assertRejected("external_reference é obrigatório", () -> order(null, "10.00", payer("a@b.com"), pix("10.00")));
        assertDoesNotThrow(() -> order("ref_1", "10.00", payer("a@b.com"), pix("10.00")));
    }

    @Test
    void boletoRequiresEmail() {
        PaymentRequest boleto = new PaymentRequest(new BigDecimal("10.00"),
                new PaymentMethod("boleto", PaymentMethodType.TICKET, null, null, null), null, null);
        assertRejected("payer.email é obrigatório", () -> order("ref_1", "10.00", null, boleto));
    }

    @Test
    void externalReferenceAcceptsOnlyAllowedCharacters() {
        assertRejected("external_reference", () -> order("ref@1", "24.50", null, card("24.50")));
        assertRejected("external_reference", () -> order("x".repeat(65), "24.50", null, card("24.50")));
    }

    @Test
    void onlyOnlineType() {
        assertRejected("type inválido", () -> new NewOrder("point", null, new BigDecimal("24.50"), null, null, null,
                null, null, null, List.of(card("24.50")), null, null, null));
    }

    @Test
    void cardRules() {
        assertRejected("token é obrigatório",
                () -> new PaymentMethod("visa", PaymentMethodType.CREDIT_CARD, null, 1, null));
        assertRejected("entre 32 e 33",
                () -> new PaymentMethod("visa", PaymentMethodType.CREDIT_CARD, "curto", 1, null));
        assertRejected("installments",
                () -> new PaymentMethod("visa", PaymentMethodType.CREDIT_CARD, CARD_TOKEN, 37, null));
        assertRejected("statement_descriptor",
                () -> new PaymentMethod("visa", PaymentMethodType.CREDIT_CARD, CARD_TOKEN, 1, "x".repeat(51)));
    }

    @Test
    void threeDsLiabilityShiftRules() {
        assertRejected("liability_shift não pode",
                () -> new OrderConfig.TransactionSecurity(ThreeDsValidation.NEVER, "required"));
        assertRejected("apenas 'required'",
                () -> new OrderConfig.TransactionSecurity(ThreeDsValidation.ON_FRAUD_RISK, "optional"));
        assertRejected("BR-SP", () -> new OrderConfig("SP", null));
    }

    @Test
    void amountsParsingAndFormatting() {
        assertEquals(new BigDecimal("24.50"), Amounts.parse("24.5", "x"));
        assertEquals("50.00", Amounts.format(Amounts.parse("50", "x")));
        assertRejected("2 casas decimais", () -> Amounts.parse("1.234", "total_amount"));
        assertRejected("deve ser um número", () -> Amounts.parse("abc", "total_amount"));
        assertRejected("negativo", () -> Amounts.parse("-1", "total_amount"));
    }

    @Test
    void unknownEnumValueListsAcceptedOnes() {
        assertRejected("credit_card, debit_card, ticket, bank_transfer", () -> PaymentMethodType.fromValue("cash"));
    }

    @Test
    void idempotencyKeyLength() {
        assertRejected("1 e 128", () -> new IdempotencyKey("x".repeat(129)));
        assertRejected("1 e 128", () -> new IdempotencyKey(" "));
    }
}
