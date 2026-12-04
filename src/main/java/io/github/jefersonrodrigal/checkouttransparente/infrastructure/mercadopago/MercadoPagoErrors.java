package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago;

import io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException;
import io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload.MpErrorResponse;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** Traduz erros HTTP do Mercado Pago para PaymentProviderException (camada de aplicação). */
final class MercadoPagoErrors {

    static final String PROVIDER_AUTH_FAILED = "provider_authentication_failed";

    private MercadoPagoErrors() {
    }

    /**
     * @param describer descrição do código de erro conforme a documentação, usada quando
     *                  o Mercado Pago não manda mensagem
     */
    static PaymentProviderException translate(RestClientResponseException ex, Function<String, String> describer) {
        int status = ex.getStatusCode().value();
        MpErrorResponse error;
        try {
            error = ex.getResponseBodyAs(MpErrorResponse.class);
        } catch (RuntimeException parseError) {
            error = null;
        }
        if (error == null) {
            return new PaymentProviderException(status, null, ex.getResponseBodyAsString(), null, ex);
        }
        MpErrorResponse.Item first = error.errors() == null || error.errors().isEmpty() ? null : error.errors().getFirst();

        String code = firstNonBlank(error.error(), first == null ? null : first.code());
        String message = firstNonBlank(error.message(), first == null ? null : first.message());
        if (message == null) {
            message = describer.apply(code);
        }
        Object details = error.errors() != null && !error.errors().isEmpty() ? error.errors() : error.cause();
        return new PaymentProviderException(status, code, message, details, ex);
    }

    /**
     * Para chamadas feitas com a credencial do próprio servidor (MP_ACCESS_TOKEN): um 401/403 do
     * Mercado Pago é falha de configuração do servidor, não do cliente da nossa API. Repassar o 401
     * faria o cliente achar que a credencial dele está errada, então vira 502 (falha no serviço externo).
     * O status e o código originais ficam em details para diagnóstico.
     */
    static PaymentProviderException serverCredentialRejected(PaymentProviderException translated) {
        int status = translated.getStatus();
        if (status != 401 && status != 403) {
            return translated;
        }
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("provider_status", status);
        details.put("provider_code", translated.getCode());
        details.put("provider_message", translated.getMessage());
        String message = "O Mercado Pago recusou a credencial configurada no servidor (HTTP " + status
                + (translated.getCode() == null ? "" : ", " + translated.getCode())
                + "). Verifique o MP_ACCESS_TOKEN.";
        return new PaymentProviderException(502, PROVIDER_AUTH_FAILED, message, details, translated);
    }

    static PaymentProviderException unavailable(ResourceAccessException ex) {
        return new PaymentProviderException(503, "service_unavailable",
                "Falha ao comunicar com o Mercado Pago: " + ex.getMessage(), null, ex);
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) return a;
        if (b != null && !b.isBlank()) return b;
        return null;
    }
}
