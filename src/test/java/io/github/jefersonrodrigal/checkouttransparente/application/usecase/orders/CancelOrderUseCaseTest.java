package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CanceledOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CancelOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class CancelOrderUseCaseTest {

    private final AtomicReference<OrderId> sentId = new AtomicReference<>();
    private final AtomicReference<IdempotencyKey> sentKey = new AtomicReference<>();
    private final OrderDetails canceled = new OrderDetails(
            new Order("ORD1", "online", "canceled", "canceled_transaction", "automatic", "automatic",
                    "ref_1", null, null, null, null, "BRA", null, null, null, List.of()),
            "12345", null, null, null, null);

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
        public java.util.List<Order.Payment> addTransactions(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId id,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions transactions,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Order.MethodDetails updateTransaction(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId orderId,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId transactionId,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate update,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails cancel(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId id,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey key) {
            sentId.set(id);
            sentKey.set(key);
            return canceled;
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
    void usesTheClientKey() {
        CanceledOrder result = new CancelOrderUseCase(gateway, () -> "generated").execute("ORD1", "client-key");

        assertSame(canceled, result.order());
        assertEquals("client-key", result.idempotencyKey());
        assertEquals("client-key", sentKey.get().value());
        assertEquals("ORD1", sentId.get().value());
    }

    @Test
    void generatesUuidWhenKeyIsMissing() {
        CanceledOrder result = new CancelOrderUseCase(gateway).execute("ORD1", " ");
        assertTrue(result.idempotencyKey().matches("[0-9a-f-]{36}"), result.idempotencyKey());
        assertEquals(result.idempotencyKey(), sentKey.get().value());
    }

    @Test
    void rejectsInvalidIdOrKeyWithoutCallingGateway() {
        var useCase = new CancelOrderUseCase(gateway);
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD/1", "k"));
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD1", "k".repeat(129)));
        assertNull(sentId.get());
    }
}
