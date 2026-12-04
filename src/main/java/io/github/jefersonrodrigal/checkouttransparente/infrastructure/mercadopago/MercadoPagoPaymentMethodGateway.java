package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.PaymentMethodGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods.AvailablePaymentMethod;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.config.MercadoPagoProperties;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.mapper.MpPaymentMethodMapper;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpPaymentMethodResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Adaptador de https://api.mercadopago.com/v1/payment_methods (GET: meios de pagamento disponíveis). */
@Component
public class MercadoPagoPaymentMethodGateway implements PaymentMethodGateway {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoPaymentMethodGateway.class);
    private static final String PAYMENT_METHODS_PATH = "/v1/payment_methods";

    private final RestClient restClient;
    private final String accessToken;

    public MercadoPagoPaymentMethodGateway(RestClient mercadoPagoRestClient, MercadoPagoProperties properties) {
        this.restClient = mercadoPagoRestClient;
        this.accessToken = properties.accessToken();
    }

    @Override
    public List<AvailablePaymentMethod> list() {
        MpPaymentMethodResponse[] response = ServerCredentialCalls.call(accessToken, "listar os meios de pagamento",
                PaymentMethodErrorDescriptions::describe, log,
                () -> restClient.get()
                        .uri(PAYMENT_METHODS_PATH)
                        .header(HttpHeaders.AUTHORIZATION, ServerCredentialCalls.bearer(accessToken))
                        .retrieve()
                        .body(MpPaymentMethodResponse[].class));
        return MpPaymentMethodMapper.toDomain(response);
    }
}
