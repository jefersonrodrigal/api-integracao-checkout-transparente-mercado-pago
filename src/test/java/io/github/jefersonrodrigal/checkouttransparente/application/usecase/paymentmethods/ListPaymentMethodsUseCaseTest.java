package io.github.jefersonrodrigal.checkouttransparente.application.usecase.paymentmethods;

import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods.AvailablePaymentMethod;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListPaymentMethodsUseCaseTest {

    @Test
    void returnsWhatTheGatewayLists() {
        var visa = new AvailablePaymentMethod("visa", "Visa", "credit_card", "active", null, null, null,
                null, null, null, null, null, null, null);

        var result = new ListPaymentMethodsUseCase(() -> List.of(visa)).execute();

        assertEquals(List.of(visa), result);
    }

    @Test
    void propagatesProviderErrors() {
        var useCase = new ListPaymentMethodsUseCase(() -> {
            throw new PaymentProviderException(503, "service_unavailable", "fora do ar", null, null);
        });

        var ex = assertThrows(PaymentProviderException.class, useCase::execute);
        assertEquals(503, ex.getStatus());
    }
}
