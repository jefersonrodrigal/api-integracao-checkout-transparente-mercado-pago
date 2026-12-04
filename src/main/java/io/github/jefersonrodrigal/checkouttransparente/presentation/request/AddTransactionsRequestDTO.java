package io.github.jefersonrodrigal.checkouttransparente.presentation.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Corpo do POST /api/v1/orders/{id}/transactions, no formato do POST /v1/orders/{order_id}/transactions. */
public record AddTransactionsRequestDTO(
        @Schema(description = "Pagamento a adicionar. A order aceita no máximo uma transação.")
        List<Payment> payments) {

    @Schema(name = "AddTransactionsPayment")
    public record Payment(
            @Schema(description = "Valor com 0 ou 2 casas decimais. Deve somar o total_amount da order.", example = "24.50")
            String amount,
            @JsonProperty("payment_method") CreateOrderRequestDTO.PaymentMethod paymentMethod) {
    }
}
