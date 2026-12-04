package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Corpo exato do POST https://api.mercadopago.com/v1/orders. Valores monetários vão como texto ("24.50"). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MpOrderRequest(
        String type,
        @JsonProperty("external_reference") String externalReference,
        @JsonProperty("total_amount") String totalAmount,
        @JsonProperty("processing_mode") String processingMode,
        @JsonProperty("capture_mode") String captureMode,
        @JsonProperty("expiration_time") String expirationTime,
        String description,
        Payer payer,
        Shipment shipment,
        Transactions transactions,
        List<Item> items,
        @JsonProperty("integration_data") IntegrationData integrationData,
        Config config) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Payer(
            String email,
            @JsonProperty("entity_type") String entityType,
            @JsonProperty("first_name") String firstName,
            @JsonProperty("last_name") String lastName,
            Identification identification,
            Phone phone,
            Address address) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Identification(String type, String number) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Phone(@JsonProperty("area_code") String areaCode, String number) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Address(
            @JsonProperty("zip_code") String zipCode,
            @JsonProperty("street_name") String streetName,
            @JsonProperty("street_number") String streetNumber,
            String neighborhood,
            String state,
            String city,
            String complement) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Shipment(Address address) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Transactions(List<Payment> payments) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Payment(
            String amount,
            @JsonProperty("payment_method") PaymentMethod paymentMethod,
            @JsonProperty("expiration_time") String expirationTime,
            @JsonProperty("date_of_expiration") String dateOfExpiration) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PaymentMethod(
            String id,
            String type,
            String token,
            Integer installments,
            @JsonProperty("statement_descriptor") String statementDescriptor) {
    }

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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record IntegrationData(
            @JsonProperty("integrator_id") String integratorId,
            @JsonProperty("platform_id") String platformId,
            Sponsor sponsor) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Sponsor(String id) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Config(Location location, Online online) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Location(@JsonProperty("state_id") String stateId) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Online(@JsonProperty("transaction_security") TransactionSecurity transactionSecurity) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record TransactionSecurity(
            String validation,
            @JsonProperty("liability_shift") String liabilityShift) {
    }
}
