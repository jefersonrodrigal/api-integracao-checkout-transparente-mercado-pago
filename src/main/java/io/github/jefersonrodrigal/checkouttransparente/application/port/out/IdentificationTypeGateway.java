package io.github.jefersonrodrigal.checkouttransparente.application.port.out;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes.IdentificationType;

import java.util.List;

/**
 * Porta de saída: quem lista os tipos de documento aceitos (implementada na infraestrutura).
 * Lança {@link io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException}
 * quando o provedor recusa o pedido ou não responde.
 */
public interface IdentificationTypeGateway {

    List<IdentificationType> list();
}
