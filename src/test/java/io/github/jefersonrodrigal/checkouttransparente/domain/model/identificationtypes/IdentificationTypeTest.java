package io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IdentificationTypeTest {

    @Test
    void checksDocumentLengthAgainstLimits() {
        var cpf = new IdentificationType("CPF", "CPF", "number", 11, 11);

        assertTrue(cpf.acceptsLength("12345678909"));
        assertFalse(cpf.acceptsLength("1234567890"));
        assertFalse(cpf.acceptsLength("123456789012"));
        assertFalse(cpf.acceptsLength(null));
    }

    @Test
    void missingLimitsDoNotRestrict() {
        var other = new IdentificationType("Otro", "Otro", "string", null, null);
        assertTrue(other.acceptsLength("1"));
        assertTrue(other.acceptsLength("a".repeat(40)));
    }
}
