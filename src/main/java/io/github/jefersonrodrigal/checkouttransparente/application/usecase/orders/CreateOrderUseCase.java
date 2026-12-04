package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CreatedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Cria uma order de pagamento.
 * Se o cliente não mandar X-Idempotency-Key, gera um UUID v4 (recomendado pela documentação).
 * Para repetir uma tentativa com segurança, o cliente deve reenviar a mesma chave.
 */
public class CreateOrderUseCase {

    private final OrderGateway gateway;
    private final Supplier<String> keyGenerator;

    public CreateOrderUseCase(OrderGateway gateway) {
        this(gateway, () -> UUID.randomUUID().toString());
    }

    public CreateOrderUseCase(OrderGateway gateway, Supplier<String> keyGenerator) {
        this.gateway = gateway;
        this.keyGenerator = keyGenerator;
    }

    public CreatedOrder execute(NewOrder order, String idempotencyKey) {
        if (order == null) {
            throw new InvalidOrderException("Corpo da requisição é obrigatório");
        }
        IdempotencyKey key = new IdempotencyKey(
                idempotencyKey == null || idempotencyKey.isBlank() ? keyGenerator.get() : idempotencyKey);
        return new CreatedOrder(gateway.create(order, key), key.value());
    }
}
