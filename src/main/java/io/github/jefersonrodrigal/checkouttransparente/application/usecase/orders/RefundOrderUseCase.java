package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.RefundedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Reembolsa uma order, total ou parcialmente (POST /v1/orders/{order_id}/refund).
 * Sem pedido (ou sem transações), o reembolso é total.
 * O X-Idempotency-Key é obrigatório no Mercado Pago: se o cliente não mandar, gera um UUID v4. Reenviar a mesma
 * chave evita reembolsar duas vezes.
 */
public class RefundOrderUseCase {

    private final OrderGateway gateway;
    private final Supplier<String> keyGenerator;

    public RefundOrderUseCase(OrderGateway gateway) {
        this(gateway, () -> UUID.randomUUID().toString());
    }

    public RefundOrderUseCase(OrderGateway gateway, Supplier<String> keyGenerator) {
        this.gateway = gateway;
        this.keyGenerator = keyGenerator;
    }

    public RefundedOrder execute(String orderId, RefundRequest request, String idempotencyKey) {
        OrderId id = new OrderId(orderId);
        RefundRequest refund = request == null ? RefundRequest.full() : request;
        IdempotencyKey key = new IdempotencyKey(
                idempotencyKey == null || idempotencyKey.isBlank() ? keyGenerator.get() : idempotencyKey);
        return new RefundedOrder(gateway.refund(id, refund, key), key.value());
    }
}
