package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

/**
 * Item da resposta do GET /v1/payment_methods (a resposta é uma lista).
 * O exemplo da documentação mostra settings, financial_institutions e processing_modes como objeto/texto,
 * mas a API devolve listas: os dois formatos são aceitos (ACCEPT_SINGLE_VALUE_AS_ARRAY).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MpPaymentMethodResponse(
        String id,
        String name,
        @JsonProperty("payment_type_id") String paymentTypeId,
        String status,
        @JsonProperty("secure_thumbnail") String secureThumbnail,
        String thumbnail,
        @JsonProperty("deferred_capture") String deferredCapture,
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<Settings> settings,
        @JsonProperty("additional_info_needed")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<String> additionalInfoNeeded,
        @JsonProperty("min_allowed_amount") BigDecimal minAllowedAmount,
        @JsonProperty("max_allowed_amount") BigDecimal maxAllowedAmount,
        @JsonProperty("accreditation_time") Integer accreditationTime,
        @JsonProperty("financial_institutions")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<FinancialInstitution> financialInstitutions,
        @JsonProperty("processing_modes")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<String> processingModes) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Settings(
            @JsonProperty("card_number") CardNumber cardNumber,
            @JsonProperty("security_code") SecurityCode securityCode,
            Bin bin) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CardNumber(Integer length, String validation) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SecurityCode(String mode, Integer length, @JsonProperty("card_location") String cardLocation) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Bin(String pattern,
                      @JsonProperty("exclusion_pattern") String exclusionPattern,
                      @JsonProperty("installments_pattern") String installmentsPattern) {
    }

    /** O id vem como número no exemplo da documentação e como texto na API; é lido como texto. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FinancialInstitution(String id, String description) {
    }
}
