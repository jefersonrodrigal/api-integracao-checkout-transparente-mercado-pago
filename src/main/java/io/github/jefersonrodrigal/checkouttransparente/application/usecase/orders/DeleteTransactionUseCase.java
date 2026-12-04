package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;

/**
 * Remove uma transação (pagamento) da order (DELETE /v1/orders/{order_id}/transactions/{transaction_id}).
 * A documentação não pede X-Idempotency-Key nesta operação.
 */
public class DeleteTransactionUseCase {

    private final OrderGateway gateway;

    public DeleteTransactionUseCase(OrderGateway gateway) {
        this.gateway = gateway;
    }

    /** Ids vazios ou com caracteres inválidos lançam InvalidOrderException sem chamar o provedor. */
    public void execute(String orderId, String transactionId) {
        gateway.deleteTransaction(new OrderId(orderId), new TransactionId(transactionId));
    }
}
