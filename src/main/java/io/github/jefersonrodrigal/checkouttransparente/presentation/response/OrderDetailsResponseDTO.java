package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Resposta do GET /api/v1/orders/{id}, com os campos do GET /v1/orders/{id} do Mercado Pago. Vazios são omitidos. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OrderDetailsResponseDTO(
        String id,
        String type,
        @JsonProperty("processing_mode") String processingMode,
        @JsonProperty("external_reference") String externalReference,
        @JsonProperty("total_amount") String totalAmount,
        @JsonProperty("total_paid_amount") String totalPaidAmount,
        @JsonProperty("integration_data") OrderSearchResponseDTO.IntegrationData integrationData,
        @JsonProperty("user_id") String userId,
        @JsonProperty("created_date") String createdDate,
        @JsonProperty("last_updated_date") String lastUpdatedDate,
        @JsonProperty("country_code") String countryCode,
        @Schema(example = "processed") String status,
        @JsonProperty("status_detail") @Schema(example = "accredited") String statusDetail,
        @JsonProperty("capture_mode") String captureMode,
        Transactions transactions,
        String description,
        List<Item> items,
        @JsonProperty("expiration_time") String expirationTime,
        @JsonProperty("client_token") String clientToken,
        Config config) {

    @Schema(name = "OrderDetailsTransactions")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Transactions(List<OrderResponseDTO.Payment> payments, List<Chargeback> chargebacks) {
    }

    @Schema(name = "OrderDetailsChargeback")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Chargeback(
            String id,
            @JsonProperty("transaction_id") String transactionId,
            @JsonProperty("case_id") String caseId,
            String status,
            List<String> references) {
    }

    @Schema(name = "OrderDetailsItem")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Item(
            String title,
            @JsonProperty("unit_price") String unitPrice,
            Integer quantity,
            String description,
            @JsonProperty("external_code") String externalCode,
            @JsonProperty("picture_url") String pictureUrl,
            @JsonProperty("category_id") String categoryId,
            String type,
            Boolean warranty,
            @JsonProperty("event_date") String eventDate) {
    }

    @Schema(name = "OrderDetailsConfig")
    public record Config(@JsonProperty("payment_method") PaymentMethodConfig paymentMethod) {
    }

    @Schema(name = "OrderDetailsPaymentMethodConfig")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PaymentMethodConfig(
            @JsonProperty("default_type") String defaultType,
            @JsonProperty("installments_cost") String installmentsCost,
            Installments installments) {
    }

    @Schema(name = "OrderDetailsInstallments")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Installments(@JsonProperty("interest_free") InterestFree interestFree, Available available) {
    }

    @Schema(name = "OrderDetailsInterestFree")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record InterestFree(String type, List<String> values) {
    }

    @Schema(name = "OrderDetailsAvailableInstallments")
    public record Available(String type) {
    }
}
