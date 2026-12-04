package io.github.jefersonrodrigal.checkouttransparente.application.usecase.paymentmethods;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.PaymentMethodGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods.AvailablePaymentMethod;

import java.util.List;

/**
 * Lista os meios de pagamento disponíveis para a conta do MP_ACCESS_TOKEN (GET /v1/payment_methods).
 * Serve para montar o checkout: quais bandeiras, Pix ou boleto aceitar e com quais limites.
 */
public class ListPaymentMethodsUseCase {

    private final PaymentMethodGateway gateway;

    public ListPaymentMethodsUseCase(PaymentMethodGateway gateway) {
        this.gateway = gateway;
    }

    public List<AvailablePaymentMethod> execute() {
        return gateway.list();
    }
}
