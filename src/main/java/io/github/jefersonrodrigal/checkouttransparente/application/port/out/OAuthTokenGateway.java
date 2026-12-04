package io.github.jefersonrodrigal.checkouttransparente.application.port.out;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.AccessToken;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.auth.createandrefreshtoken.OAuthTokenRequest;

/** Porta de saída: quem emite tokens OAuth (implementada na infraestrutura). */
public interface OAuthTokenGateway {

    /**
     * @throws io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException
     *         quando o provedor recusa o pedido ou não responde
     */
    AccessToken requestToken(OAuthTokenRequest request);
}
