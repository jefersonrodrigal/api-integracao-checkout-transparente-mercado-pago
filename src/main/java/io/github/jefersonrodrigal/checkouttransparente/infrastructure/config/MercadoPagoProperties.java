package io.github.jefersonrodrigal.checkouttransparente.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configurações do cliente Mercado Pago (prefixo "mercadopago" no application.yaml).
 * accessToken é enviado como Bearer nas chamadas autenticadas (ex.: /v1/orders).
 * As credenciais OAuth (client_id/client_secret) não ficam aqui: vêm sempre no corpo do POST /api/v1/auth.
 */
@ConfigurationProperties(prefix = "mercadopago")
public record MercadoPagoProperties(
        String baseUrl,
        String accessToken,
        Duration connectTimeout,
        Duration readTimeout) {

    public MercadoPagoProperties {
        if (baseUrl == null || baseUrl.isBlank()) baseUrl = "https://api.mercadopago.com";
        if (connectTimeout == null) connectTimeout = Duration.ofSeconds(10);
        if (readTimeout == null) readTimeout = Duration.ofSeconds(30);
    }

    @Override
    public String toString() {
        return "MercadoPagoProperties[baseUrl=" + baseUrl + ", accessToken=***]";
    }
}
