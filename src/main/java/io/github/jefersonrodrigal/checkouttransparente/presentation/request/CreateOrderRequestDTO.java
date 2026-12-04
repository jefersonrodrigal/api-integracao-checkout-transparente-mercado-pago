package io.github.jefersonrodrigal.checkouttransparente.presentation.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Corpo do POST /api/v1/orders. Segue o formato do Mercado Pago (snake_case, valores como texto "24.50").
 * type e processing_mode são opcionais: padrão "online" e "automatic".
 */
public record CreateOrderRequestDTO(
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

    @Schema(name = "OrderRequestPayer")
    public record Payer(
            String email,
            @JsonProperty("entity_type") String entityType,
            @JsonProperty("first_name") String firstName,
            @JsonProperty("last_name") String lastName,
            Identification identification,
            Phone phone,
            Address address) {
    }

    @Schema(name = "OrderRequestIdentification")
    public record Identification(String type, String number) {
    }

    @Schema(name = "OrderRequestPhone")
    public record Phone(@JsonProperty("area_code") String areaCode, String number) {
    }

    @Schema(name = "OrderRequestAddress")
    public record Address(
            @JsonProperty("zip_code") String zipCode,
            @JsonProperty("street_name") String streetName,
            @JsonProperty("street_number") String streetNumber,
            String neighborhood,
            String state,
            String city,
            String complement) {
    }

    @Schema(name = "OrderRequestShipment")
    public record Shipment(Address address) {
    }

    @Schema(name = "OrderRequestTransactions")
    public record Transactions(List<Payment> payments) {
    }

    @Schema(name = "OrderRequestPayment")
    public record Payment(
            String amount,
            @JsonProperty("payment_method") PaymentMethod paymentMethod,
            @JsonProperty("expiration_time") String expirationTime,
            @JsonProperty("date_of_expiration") String dateOfExpiration) {
    }

    @Schema(name = "OrderRequestPaymentMethod")
    public record PaymentMethod(
            String id,
            String type,
            String token,
            Integer installments,
            @JsonProperty("statement_descriptor") String statementDescriptor) {
    }

    @Schema(name = "OrderRequestItem")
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

    @Schema(name = "OrderRequestIntegrationData")
    public record IntegrationData(
            @JsonProperty("integrator_id") String integratorId,
            @JsonProperty("platform_id") String platformId,
            Sponsor sponsor) {
    }

    @Schema(name = "OrderRequestSponsor")
    public record Sponsor(String id) {
    }

    @Schema(name = "OrderRequestConfig")
    public record Config(Location location, Online online) {
    }

    @Schema(name = "OrderRequestLocation")
    public record Location(@JsonProperty("state_id") String stateId) {
    }

    @Schema(name = "OrderRequestOnline")
    public record Online(@JsonProperty("transaction_security") TransactionSecurity transactionSecurity) {
    }

    @Schema(name = "OrderRequestTransactionSecurity")
    public record TransactionSecurity(
            String validation,
            @JsonProperty("liability_shift") String liabilityShift) {
    }
}
