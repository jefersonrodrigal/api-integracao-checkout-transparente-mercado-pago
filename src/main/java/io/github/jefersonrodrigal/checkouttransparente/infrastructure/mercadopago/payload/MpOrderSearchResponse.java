package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Resposta do GET /v1/orders (busca). Os números de paging chegam como texto ("54") ou número. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MpOrderSearchResponse(List<Item> data, Paging paging) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            String id,
            String type,
            @JsonProperty("processing_mode") String processingMode,
            @JsonProperty("external_reference") String externalReference,
            @JsonProperty("total_amount") String totalAmount,
            @JsonProperty("total_paid_amount") String totalPaidAmount,
            @JsonProperty("user_id") String userId,
            String status,
            @JsonProperty("status_detail") String statusDetail,
            @JsonProperty("capture_mode") String captureMode,
            String currency,
            @JsonProperty("created_date") String createdDate,
            @JsonProperty("last_updated_date") String lastUpdatedDate,
            @JsonProperty("integration_data") IntegrationData integrationData,
            MpOrderResponse.Transactions transactions) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record IntegrationData(
            @JsonProperty("application_id") String applicationId,
            @JsonProperty("integrator_id") String integratorId,
            @JsonProperty("platform_id") String platformId,
            Sponsor sponsor) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Sponsor(String id) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Paging(
            String total,
            @JsonProperty("total_pages") String totalPages,
            String offset,
            String limit) {
    }
}
