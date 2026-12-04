package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Resposta do GET /v1/orders/{id} e do POST /v1/orders/{id}/process: os campos da criação ({@link MpOrderResponse}) mais user_id,
 * integration_data, items, transactions.chargebacks e config.payment_method.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MpOrderDetailsResponse(
        String id,
        String type,
        String status,
        @JsonProperty("status_detail") String statusDetail,
        @JsonProperty("processing_mode") String processingMode,
        @JsonProperty("capture_mode") String captureMode,
        @JsonProperty("external_reference") String externalReference,
        String description,
        @JsonProperty("total_amount") String totalAmount,
        @JsonProperty("total_paid_amount") String totalPaidAmount,
        @JsonProperty("expiration_time") String expirationTime,
        @JsonProperty("country_code") String countryCode,
        @JsonProperty("created_date") String createdDate,
        @JsonProperty("last_updated_date") String lastUpdatedDate,
        @JsonProperty("client_token") String clientToken,
        @JsonProperty("user_id") String userId,
        @JsonProperty("integration_data") MpOrderSearchResponse.IntegrationData integrationData,
        Transactions transactions,
        List<Item> items,
        Config config) {

    /** Os campos comuns, no formato da resposta da criação, para reaproveitar o mapeamento. */
    public MpOrderResponse asOrderResponse() {
        return new MpOrderResponse(id, type, status, statusDetail, processingMode, captureMode, externalReference,
                description, totalAmount, totalPaidAmount, expirationTime, countryCode, createdDate, lastUpdatedDate,
                clientToken, transactions == null ? null : new MpOrderResponse.Transactions(transactions.payments()));
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Transactions(List<MpOrderResponse.Payment> payments, List<Chargeback> chargebacks) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Chargeback(
            String id,
            @JsonProperty("transaction_id") String transactionId,
            @JsonProperty("case_id") String caseId,
            String status,
            List<String> references) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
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

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Config(@JsonProperty("payment_method") PaymentMethodConfig paymentMethod) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentMethodConfig(
            @JsonProperty("default_type") String defaultType,
            @JsonProperty("installments_cost") String installmentsCost,
            Installments installments) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Installments(
            @JsonProperty("interest_free") InterestFree interestFree,
            Available available) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InterestFree(String type, List<String> values) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Available(String type) {
    }
}
