package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.UpdatedTransaction;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class UpdateTransactionUseCaseTest {

    private final AtomicReference<OrderId> sentOrder = new AtomicReference<>();
    private final AtomicReference<TransactionId> sentTransaction = new AtomicReference<>();
    private final AtomicReference<IdempotencyKey> sentKey = new AtomicReference<>();
    private final Order.MethodDetails updated = new Order.MethodDetails("visa", "credit_card", 6, null, null,
            null, null, null, null, null, null, null, null, null, null);
    private final PaymentMethodUpdate update = new PaymentMethodUpdate(null, null, null, 6, null);

    private final OrderGateway gateway = new OrderGateway() {
        @Override
        public Order create(NewOrder order, IdempotencyKey idempotencyKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public OrderDetails get(OrderId id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public OrderDetails process(OrderId id, IdempotencyKey key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Order.Payment> addTransactions(OrderId id, NewTransactions t, IdempotencyKey key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Order.MethodDetails updateTransaction(OrderId orderId, TransactionId transactionId,
                                                     PaymentMethodUpdate u, IdempotencyKey key) {
            sentOrder.set(orderId);
            sentTransaction.set(transactionId);
            sentKey.set(key);
            return updated;
        }

        @Override
        public io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails cancel(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId id,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails capture(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId id,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund refund(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId id,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest request,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void deleteTransaction(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId orderId,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId transactionId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public OrderSearchResult search(OrderSearchCriteria criteria) {
            throw new UnsupportedOperationException();
        }
    };

    @Test
    void updatesWithClientKey() {
        UpdatedTransaction result = new UpdateTransactionUseCase(gateway, () -> "generated")
                .execute("ORD1", "PAY1", update, "client-key");

        assertSame(updated, result.paymentMethod());
        assertEquals("client-key", result.idempotencyKey());
        assertEquals("ORD1", sentOrder.get().value());
        assertEquals("PAY1", sentTransaction.get().value());
    }

    @Test
    void generatesKeyWhenMissing() {
        UpdatedTransaction result = new UpdateTransactionUseCase(gateway, () -> "generated")
                .execute("ORD1", "PAY1", update, " ");
        assertEquals("generated", result.idempotencyKey());
        assertEquals("generated", sentKey.get().value());
    }

    @Test
    void rejectsInvalidInputWithoutCallingGateway() {
        var useCase = new UpdateTransactionUseCase(gateway);
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD/1", "PAY1", update, "k"));
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD1", "PAY 1", update, "k"));
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD1", "PAY1", null, "k"));
        assertNull(sentOrder.get());
    }
}
