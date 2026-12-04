package io.github.jefersonrodrigal.checkouttransparente.presentation.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Resposta do POST /api/v1/orders. Campos vazios são omitidos. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OrderResponseDTO(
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
        Transactions transactions) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(name = "OrderResponseTransactions")
    public record Transactions(List<Payment> payments) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(name = "OrderResponsePayment")
    public record Payment(
            String id,
            String status,
            @JsonProperty("status_detail") String statusDetail,
            String amount,
            @JsonProperty("paid_amount") String paidAmount,
            @JsonProperty("taxes_amount") String taxesAmount,
            @JsonProperty("reference_id") String referenceId,
            @JsonProperty("expiration_time") String expirationTime,
            @JsonProperty("date_of_expiration") String dateOfExpiration,
            @JsonProperty("payment_method") PaymentMethod paymentMethod) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(name = "OrderResponsePaymentMethod")
    public record PaymentMethod(
            String id,
            String type,
            Integer installments,
            @JsonProperty("installment_amount") String installmentAmount,
            @JsonProperty("statement_descriptor") String statementDescriptor,
            @JsonProperty("ticket_url") String ticketUrl,
            @JsonProperty("barcode_content") String barcodeContent,
            String reference,
            @JsonProperty("verification_code") String verificationCode,
            @JsonProperty("financial_institution") String financialInstitution,
            @JsonProperty("digitable_line") String digitableLine,
            @JsonProperty("qr_code") String qrCode,
            @JsonProperty("qr_code_base64") String qrCodeBase64,
            @JsonProperty("e2e_id") String e2eId,
            @JsonProperty("transaction_security") TransactionSecurity transactionSecurity) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(name = "OrderResponseTransactionSecurity")
    public record TransactionSecurity(
            String validation,
            @JsonProperty("liability_shift") String liabilityShift,
            String url,
            String id,
            String type,
            String status) {
    }
}
