package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/**
 * Configurações da order.
 * stateId: código da região do pagador (ex.: BR-SP). transactionSecurity: 3DS para cartões.
 */
public record OrderConfig(String stateId, TransactionSecurity transactionSecurity) {

    public OrderConfig {
        Checks.require(stateId == null || stateId.matches("[A-Z]{2}-[A-Z]{2}"),
                "config.location.state_id deve seguir o formato BR-SP");
    }

    /** liabilityShift: só "required", e não pode ser enviado com validation = never. */
    public record TransactionSecurity(ThreeDsValidation validation, String liabilityShift) {

        public static final String LIABILITY_SHIFT_REQUIRED = "required";

        public TransactionSecurity {
            Checks.require(liabilityShift == null || LIABILITY_SHIFT_REQUIRED.equals(liabilityShift),
                    "config.online.transaction_security.liability_shift aceita apenas 'required'");
            Checks.require(liabilityShift == null || validation != ThreeDsValidation.NEVER,
                    "config.online.transaction_security.liability_shift não pode ser enviado com validation = never");
        }
    }
}
