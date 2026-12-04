package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;

import java.math.BigDecimal;
import java.util.List;

/** Order devolvida pela busca. status/statusDetail ficam como texto (a API pode trazer valores novos). */
public record FoundOrder(
        String id,
        String type,
        String processingMode,
        String externalReference,
        BigDecimal totalAmount,
        BigDecimal totalPaidAmount,
        String userId,
        String status,
        String statusDetail,
        String captureMode,
        String currency,
        String createdDate,
        String lastUpdatedDate,
        IntegrationInfo integrationData,
        List<Order.Payment> payments) {

    public FoundOrder {
        payments = payments == null ? List.of() : payments.stream().filter(p -> p != null).toList();
    }

    public record IntegrationInfo(String applicationId, String integratorId, String platformId, String sponsorId) {
    }
}
