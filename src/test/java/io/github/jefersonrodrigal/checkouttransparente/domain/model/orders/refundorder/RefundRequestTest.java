package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RefundRequestTest {

    private static RefundRequest.Item item(String id, String amount) {
        return new RefundRequest.Item(new TransactionId(id), amount == null ? null : new BigDecimal(amount));
    }

    @Test
    void withoutTransactionsIsFullRefund() {
        assertTrue(RefundRequest.full().isFull());
        assertTrue(new RefundRequest(null).isFull());
        assertTrue(new RefundRequest(List.of()).isFull());
    }

    @Test
    void partialRefundWithOneTransaction() {
        RefundRequest request = new RefundRequest(List.of(item("PAY1", "24.50")));
        assertFalse(request.isFull());
        assertEquals(1, request.transactions().size());
    }

    @Test
    void acceptsAtMostOneTransaction() {
        var ex = assertThrows(InvalidOrderException.class,
                () -> new RefundRequest(List.of(item("PAY1", "1"), item("PAY2", "1"))));
        assertTrue(ex.getMessage().contains("no máximo 1"), ex.getMessage());
    }

    @Test
    void rejectsNullItem() {
        assertThrows(InvalidOrderException.class, () -> new RefundRequest(Arrays.asList((RefundRequest.Item) null)));
    }

    @Test
    void partialItemRequiresIdAndPositiveAmount() {
        assertThrows(InvalidOrderException.class, () -> new RefundRequest.Item(null, BigDecimal.ONE));
        var missing = assertThrows(InvalidOrderException.class, () -> item("PAY1", null));
        assertTrue(missing.getMessage().contains("reembolso total"), missing.getMessage());
        assertThrows(InvalidOrderException.class, () -> item("PAY1", "0"));
    }
}
