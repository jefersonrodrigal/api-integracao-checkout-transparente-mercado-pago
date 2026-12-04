package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado do reembolso devolvido pelo Mercado Pago: status da order (ex.: processed/refunded) e
 * detalhe (refunded ou partially_refunded), com os reembolsos criados.
 */
public record OrderRefund(String id, String status, String statusDetail, List<Refund> refunds) {

    public OrderRefund {
        refunds = refunds == null ? List.of() : List.copyOf(refunds);
    }

    /** Um reembolso: id próprio (REF...), id do pagamento reembolsado, valor, status e e2e_id (Pix). */
    public record Refund(String id, String transactionId, String referenceId, BigDecimal amount, String status,
                         String e2eId) {
    }
}
