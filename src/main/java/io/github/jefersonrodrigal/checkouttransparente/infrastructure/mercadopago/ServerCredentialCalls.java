package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import org.slf4j.Logger;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Chamadas ao Mercado Pago feitas com o Access Token do próprio servidor (MP_ACCESS_TOKEN):
 * falha clara sem token (500 missing_access_token), tradução dos erros do Mercado Pago, 401/403 viram
 * 502 provider_authentication_failed (registrado em log), falha de rede vira 503 e resposta vazia vira 502.
 */
final class ServerCredentialCalls {

    private ServerCredentialCalls() {
    }

    static <T> T call(String accessToken, String operation, Function<String, String> describer, Logger log,
                      Supplier<T> request) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new PaymentProviderException(500, "missing_access_token",
                    "Access Token do Mercado Pago não configurado. Defina a variável de ambiente MP_ACCESS_TOKEN.",
                    null, null);
        }
        T response;
        try {
            response = request.get();
        } catch (RestClientResponseException ex) {
            PaymentProviderException translated = MercadoPagoErrors.serverCredentialRejected(
                    MercadoPagoErrors.translate(ex, describer));
            if (MercadoPagoErrors.PROVIDER_AUTH_FAILED.equals(translated.getCode())) {
                log.error("Mercado Pago recusou o Access Token do servidor ao {}: {}", operation, translated.getDetails());
            }
            throw translated;
        } catch (ResourceAccessException ex) {
            throw MercadoPagoErrors.unavailable(ex);
        }
        if (response == null) {
            throw new PaymentProviderException(502, "empty_response", "O Mercado Pago respondeu sem corpo.", null, null);
        }
        return response;
    }

    static String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }
}
