package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.ProcessedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Processa uma order criada com processing_mode = manual (POST /v1/orders/{order_id}/process).
 * Como na criação, o X-Idempotency-Key é obrigatório no Mercado Pago: se o cliente não mandar, gera um UUID v4.
 * Para repetir uma tentativa com segurança, o cliente deve reenviar a mesma chave.
 */
public class ProcessOrderUseCase {

    private final OrderGateway gateway;
    private final Supplier<String> keyGenerator;

    public ProcessOrderUseCase(OrderGateway gateway) {
        this(gateway, () -> UUID.randomUUID().toString());
    }

    public ProcessOrderUseCase(OrderGateway gateway, Supplier<String> keyGenerator) {
        this.gateway = gateway;
        this.keyGenerator = keyGenerator;
    }

    public ProcessedOrder execute(String orderId, String idempotencyKey) {
        OrderId id = new OrderId(orderId);
        IdempotencyKey key = new IdempotencyKey(
                idempotencyKey == null || idempotencyKey.isBlank() ? keyGenerator.get() : idempotencyKey);
        return new ProcessedOrder(gateway.process(id, key), key.value());
    }
}
