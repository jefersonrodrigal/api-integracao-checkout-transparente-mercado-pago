package io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AvailablePaymentMethodTest {

    @Test
    void missingListsBecomeEmpty() {
        var method = new AvailablePaymentMethod("pix", "PIX", "bank_transfer", "active", null, null,
                "does_not_apply", null, null, null, null, null, null, null);

        assertEquals(List.of(), method.settings());
        assertEquals(List.of(), method.additionalInfoNeeded());
        assertEquals(List.of(), method.financialInstitutions());
        assertEquals(List.of(), method.processingModes());
    }

    @Test
    void nullItemsAreDropped() {
        var method = new AvailablePaymentMethod("visa", "Visa", "credit_card", "active", null, null, null,
                Arrays.asList(null, new AvailablePaymentMethod.Settings(null, null, null)),
                Arrays.asList(null, "cardholder_name"), null, null, null, null, Arrays.asList("aggregator", null));

        assertEquals(1, method.settings().size());
        assertEquals(List.of("cardholder_name"), method.additionalInfoNeeded());
        assertEquals(List.of("aggregator"), method.processingModes());
    }
}
