package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class OrderIdTest {

    @Test
    void acceptsMercadoPagoIdAndTrims() {
        assertEquals("ORD01J49MMW3SSBK5PSV3DFR32959", new OrderId(" ORD01J49MMW3SSBK5PSV3DFR32959 ").value());
    }

    @Test
    void isRequired() {
        assertEquals("id da order é obrigatório", assertThrows(InvalidOrderException.class, () -> new OrderId(" ")).getMessage());
        assertThrows(InvalidOrderException.class, () -> new OrderId(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"../users/me", "ORD 1", "ORD/1", "ORD?x=1", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"})
    void rejectsCharactersThatWouldChangeTheUrl(String id) {
        assertTrue(assertThrows(InvalidOrderException.class, () -> new OrderId(id)).getMessage().startsWith("id da order inválido"));
    }
}
