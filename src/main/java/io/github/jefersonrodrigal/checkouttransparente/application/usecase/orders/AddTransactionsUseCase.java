package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.AddedTransactions;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Adiciona transações (pagamentos) a uma order em modo manual (POST /v1/orders/{order_id}/transactions).
 * Se o cliente não mandar X-Idempotency-Key, gera um UUID v4, como na criação.
 */
public class AddTransactionsUseCase {

    private final OrderGateway gateway;
    private final Supplier<String> keyGenerator;

    public AddTransactionsUseCase(OrderGateway gateway) {
        this(gateway, () -> UUID.randomUUID().toString());
    }

    public AddTransactionsUseCase(OrderGateway gateway, Supplier<String> keyGenerator) {
        this.gateway = gateway;
        this.keyGenerator = keyGenerator;
    }

    public AddedTransactions execute(String orderId, NewTransactions transactions, String idempotencyKey) {
        OrderId id = new OrderId(orderId);
        if (transactions == null) {
            throw new InvalidOrderException("Corpo da requisição é obrigatório");
        }
        IdempotencyKey key = new IdempotencyKey(
                idempotencyKey == null || idempotencyKey.isBlank() ? keyGenerator.get() : idempotencyKey);
        return new AddedTransactions(gateway.addTransactions(id, transactions, key), key.value());
    }
}
