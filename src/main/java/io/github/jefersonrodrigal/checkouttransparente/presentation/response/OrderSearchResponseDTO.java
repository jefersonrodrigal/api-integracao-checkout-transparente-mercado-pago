package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Resposta do GET /api/v1/orders: campos do GET /v1/orders do Mercado Pago; paging com números em vez de texto. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OrderSearchResponseDTO(
        @Schema(description = "Orders encontradas") List<Item> data,
        Paging paging) {

    @Schema(name = "OrderSearchItem")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Item(
            String id,
            String type,
            @JsonProperty("processing_mode") String processingMode,
            @JsonProperty("external_reference") String externalReference,
            @JsonProperty("total_amount") String totalAmount,
            @JsonProperty("total_paid_amount") String totalPaidAmount,
            @JsonProperty("user_id") String userId,
            @Schema(example = "processed") String status,
            @JsonProperty("status_detail") @Schema(example = "accredited") String statusDetail,
            @JsonProperty("capture_mode") String captureMode,
            String currency,
            @JsonProperty("created_date") String createdDate,
            @JsonProperty("last_updated_date") String lastUpdatedDate,
            @JsonProperty("integration_data") IntegrationData integrationData,
            OrderResponseDTO.Transactions transactions) {
    }

    @Schema(name = "OrderSearchIntegrationData")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record IntegrationData(
            @JsonProperty("application_id") String applicationId,
            @JsonProperty("integrator_id") String integratorId,
            @JsonProperty("platform_id") String platformId,
            Sponsor sponsor) {
    }

    @Schema(name = "OrderSearchSponsor")
    public record Sponsor(String id) {
    }

    @Schema(name = "OrderSearchPaging")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Paging(
            @Schema(description = "Total de orders encontradas") Long total,
            @JsonProperty("total_pages") @Schema(description = "Total de páginas") Long totalPages,
            @Schema(description = "Itens pulados") Long offset,
            @Schema(description = "Itens por página") Long limit) {
    }
}
