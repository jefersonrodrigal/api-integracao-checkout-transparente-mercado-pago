package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

/** Item da resposta do GET /api/v1/payment-methods, no formato do GET /v1/payment_methods do Mercado Pago. */
public record PaymentMethodResponseDTO(
        @Schema(example = "visa") String id,
        @Schema(example = "Visa") String name,
        @Schema(description = "credit_card, debit_card, ticket, bank_transfer, atm, prepaid_card...", example = "credit_card")
        @JsonProperty("payment_type_id") String paymentTypeId,
        @Schema(example = "active") String status,
        @JsonProperty("secure_thumbnail") String secureThumbnail,
        String thumbnail,
        @Schema(description = "supported, unsupported ou does_not_apply", example = "supported")
        @JsonProperty("deferred_capture") String deferredCapture,
        List<Settings> settings,
        @Schema(description = "Dados extras exigidos do pagador, ex.: cardholder_identification_number")
        @JsonProperty("additional_info_needed") List<String> additionalInfoNeeded,
        @Schema(example = "0.5") @JsonProperty("min_allowed_amount") BigDecimal minAllowedAmount,
        @Schema(example = "60000") @JsonProperty("max_allowed_amount") BigDecimal maxAllowedAmount,
        @Schema(description = "Prazo de crédito do valor, em minutos", example = "2880")
        @JsonProperty("accreditation_time") Integer accreditationTime,
        @JsonProperty("financial_institutions") List<FinancialInstitution> financialInstitutions,
        @Schema(example = "[\"aggregator\"]") @JsonProperty("processing_modes") List<String> processingModes) {

    public record Settings(
            @JsonProperty("card_number") CardNumber cardNumber,
            @JsonProperty("security_code") SecurityCode securityCode,
            Bin bin) {
    }

    public record CardNumber(@Schema(example = "16") Integer length, @Schema(example = "standard") String validation) {
    }

    public record SecurityCode(
            @Schema(example = "mandatory") String mode,
            @Schema(example = "3") Integer length,
            @Schema(example = "back") @JsonProperty("card_location") String cardLocation) {
    }

    public record Bin(
            @Schema(example = "^4") String pattern,
            @JsonProperty("exclusion_pattern") String exclusionPattern,
            @JsonProperty("installments_pattern") String installmentsPattern) {
    }

    public record FinancialInstitution(String id, String description) {
    }
}
