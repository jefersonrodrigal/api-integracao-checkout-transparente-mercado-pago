package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CapturedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Captura totalmente uma order autorizada (POST /v1/orders/{order_id}/capture): todos os pagamentos são capturados.
 * Só orders com status action_required e status_detail waiting_capture (criadas com capture_mode = manual) podem ser
 * capturadas; quem decide é o Mercado Pago (409 cannot_capture_order).
 * O X-Idempotency-Key é obrigatório no Mercado Pago: se o cliente não mandar, gera um UUID v4.
 */
public class CaptureOrderUseCase {

    private final OrderGateway gateway;
    private final Supplier<String> keyGenerator;

    public CaptureOrderUseCase(OrderGateway gateway) {
        this(gateway, () -> UUID.randomUUID().toString());
    }

    public CaptureOrderUseCase(OrderGateway gateway, Supplier<String> keyGenerator) {
        this.gateway = gateway;
        this.keyGenerator = keyGenerator;
    }

    public CapturedOrder execute(String orderId, String idempotencyKey) {
        OrderId id = new OrderId(orderId);
        IdempotencyKey key = new IdempotencyKey(
                idempotencyKey == null || idempotencyKey.isBlank() ? keyGenerator.get() : idempotencyKey);
        return new CapturedOrder(gateway.capture(id, key), key.value());
    }
}
