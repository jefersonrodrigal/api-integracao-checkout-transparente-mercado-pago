package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.UpdatedTransaction;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Atualiza o meio de pagamento de uma transação da order
 * (PUT /v1/orders/{order_id}/transactions/{transaction_id}).
 * Se o cliente não mandar X-Idempotency-Key, gera um UUID v4, como nas outras operações de escrita.
 */
public class UpdateTransactionUseCase {

    private final OrderGateway gateway;
    private final Supplier<String> keyGenerator;

    public UpdateTransactionUseCase(OrderGateway gateway) {
        this(gateway, () -> UUID.randomUUID().toString());
    }

    public UpdateTransactionUseCase(OrderGateway gateway, Supplier<String> keyGenerator) {
        this.gateway = gateway;
        this.keyGenerator = keyGenerator;
    }

    public UpdatedTransaction execute(String orderId, String transactionId, PaymentMethodUpdate update,
                                      String idempotencyKey) {
        OrderId order = new OrderId(orderId);
        TransactionId transaction = new TransactionId(transactionId);
        if (update == null) {
            throw new InvalidOrderException("payment_method é obrigatório");
        }
        IdempotencyKey key = new IdempotencyKey(
                idempotencyKey == null || idempotencyKey.isBlank() ? keyGenerator.get() : idempotencyKey);
        return new UpdatedTransaction(gateway.updateTransaction(order, transaction, update, key), key.value());
    }
}
