package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder.OrderFixtures.card;
import static io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder.OrderFixtures.pix;
import static org.junit.jupiter.api.Assertions.*;

class NewTransactionsTest {

    @Test
    void acceptsOnePayment() {
        assertEquals(1, new NewTransactions(List.of(pix("80"))).payments().size());
    }

    @Test
    void paymentsAreRequired() {
        assertTrue(assertThrows(InvalidOrderException.class, () -> new NewTransactions(null))
                .getMessage().startsWith("payments é obrigatório"));
        assertThrows(InvalidOrderException.class, () -> new NewTransactions(List.of()));
    }

    @Test
    void orderAcceptsAtMostOneTransaction() {
        var ex = assertThrows(InvalidOrderException.class,
                () -> new NewTransactions(List.of(pix("40"), card("40"))));
        assertTrue(ex.getMessage().contains("no máximo 1"), ex.getMessage());
    }

    @Test
    void rejectsNullItems() {
        List<io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.PaymentRequest> list = new ArrayList<>();
        list.add(null);
        assertThrows(InvalidOrderException.class, () -> new NewTransactions(list));
    }
}
