package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.AddedTransactions;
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
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder.OrderFixtures.pix;
import static org.junit.jupiter.api.Assertions.*;

class AddTransactionsUseCaseTest {

    private final AtomicReference<OrderId> sentId = new AtomicReference<>();
    private final AtomicReference<IdempotencyKey> sentKey = new AtomicReference<>();
    private final List<Order.Payment> created = List.of(new Order.Payment("PAY1", "created", "created",
            null, null, null, null, null, null, null));
    private final NewTransactions transactions = new NewTransactions(List.of(pix("80")));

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
            sentId.set(id);
            sentKey.set(key);
            return created;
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
    void usesTheClientKey() {
        AddedTransactions result = new AddTransactionsUseCase(gateway, () -> "generated")
                .execute("ORD1", transactions, "client-key");

        assertEquals(created, result.payments());
        assertEquals("client-key", result.idempotencyKey());
        assertEquals("ORD1", sentId.get().value());
    }

    @Test
    void generatesKeyWhenMissing() {
        AddedTransactions result = new AddTransactionsUseCase(gateway, () -> "generated")
                .execute("ORD1", transactions, null);
        assertEquals("generated", result.idempotencyKey());
        assertEquals("generated", sentKey.get().value());
    }

    @Test
    void rejectsInvalidInputWithoutCallingGateway() {
        var useCase = new AddTransactionsUseCase(gateway);
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD/1", transactions, "k"));
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD1", null, "k"));
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD1", transactions, "k".repeat(129)));
        assertNull(sentId.get());
    }
}
