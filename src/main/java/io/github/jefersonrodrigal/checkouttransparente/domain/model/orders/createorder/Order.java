package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Order criada pelo Mercado Pago.
 * status/statusDetail ficam como texto: a API pode devolver valores novos
 * (ex.: created, processed, action_required / accredited, waiting_transfer).
 */
public record Order(
        String id,
        String type,
        String status,
        String statusDetail,
        String processingMode,
        String captureMode,
        String externalReference,
        String description,
        BigDecimal totalAmount,
        BigDecimal totalPaidAmount,
        String expirationTime,
        String countryCode,
        String createdDate,
        String lastUpdatedDate,
        String clientToken,
        List<Payment> payments) {

    public Order {
        payments = payments == null ? List.of() : List.copyOf(payments);
    }

    public record Payment(
            String id,
            String status,
            String statusDetail,
            BigDecimal amount,
            BigDecimal paidAmount,
            BigDecimal taxesAmount,
            String referenceId,
            String expirationTime,
            String dateOfExpiration,
            MethodDetails paymentMethod) {
    }

    /** Dados do meio de pagamento devolvidos: QR Code (Pix), linha digitável (boleto), 3DS (cartão)... */
    public record MethodDetails(
            String id,
            String type,
            Integer installments,
            BigDecimal installmentAmount,
            String statementDescriptor,
            String ticketUrl,
            String barcodeContent,
            String reference,
            String verificationCode,
            String financialInstitution,
            String digitableLine,
            String qrCode,
            String qrCodeBase64,
            String e2eId,
            Security transactionSecurity) {
    }

    /** Resultado do 3DS: url do desafio quando status = action_required / pending_challenge. */
    public record Security(
            String validation,
            String liabilityShift,
            String url,
            String id,
            String type,
            String status) {
    }

    @Override
    public String toString() {
        return "Order[id=" + id + ", status=" + status + ", statusDetail=" + statusDetail + "]";
    }
}
