package io.github.jefersonrodrigal.checkouttransparente.application.port.out;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods.AvailablePaymentMethod;

import java.util.List;

/**
 * Porta de saída: quem lista os meios de pagamento disponíveis (implementada na infraestrutura).
 * Lança {@link io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException}
 * quando o provedor recusa o pedido ou não responde.
 */
public interface PaymentMethodGateway {

    List<AvailablePaymentMethod> list();
}
