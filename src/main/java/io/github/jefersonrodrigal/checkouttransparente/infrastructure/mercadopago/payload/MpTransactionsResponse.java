package io.github.jefersonrodrigal.checkouttransparente.infrastructure.mercadopago.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Resposta do POST /v1/orders/{order_id}/transactions: os pagamentos criados. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MpTransactionsResponse(List<MpOrderResponse.Payment> payments) {
}
