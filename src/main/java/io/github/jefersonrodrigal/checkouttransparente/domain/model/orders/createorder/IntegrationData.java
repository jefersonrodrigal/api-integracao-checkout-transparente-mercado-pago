package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Identificadores de integrador, plataforma e sponsor no Mercado Pago. */
public record IntegrationData(String integratorId, String platformId, String sponsorId) {
}
