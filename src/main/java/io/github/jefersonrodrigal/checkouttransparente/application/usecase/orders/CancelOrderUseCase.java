package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CanceledOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Cancela uma order e suas transações (POST /v1/orders/{order_id}/cancel).
 * Só orders com status created ou action_required podem ser canceladas; quem decide é o Mercado Pago (409 cannot_cancel_order).
 * O X-Idempotency-Key é obrigatório no Mercado Pago: se o cliente não mandar, gera um UUID v4.
 */
public class CancelOrderUseCase {

    private final OrderGateway gateway;
    private final Supplier<String> keyGenerator;

    public CancelOrderUseCase(OrderGateway gateway) {
        this(gateway, () -> UUID.randomUUID().toString());
    }

    public CancelOrderUseCase(OrderGateway gateway, Supplier<String> keyGenerator) {
        this.gateway = gateway;
        this.keyGenerator = keyGenerator;
    }

    public CanceledOrder execute(String orderId, String idempotencyKey) {
        OrderId id = new OrderId(orderId);
        IdempotencyKey key = new IdempotencyKey(
                idempotencyKey == null || idempotencyKey.isBlank() ? keyGenerator.get() : idempotencyKey);
        return new CanceledOrder(gateway.cancel(id, key), key.value());
    }
}
