package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.CreatedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CreateOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static io.github.jefersonrodrigal.checkouttransparente.domain.model.CreateOrder.OrderFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class CreateOrderUseCaseTest {

    private final AtomicReference<IdempotencyKey> sentKey = new AtomicReference<>();
    private final Order created = new Order("ORD1", "online", "processed", "accredited", "automatic", "automatic",
            "ref_1", null, null, null, null, "BRA", null, null, null, List.of());

    /** Gateway falso: guarda a chave recebida e devolve a order criada. */
    private final OrderGateway gateway = new OrderGateway() {
        @Override
        public Order create(NewOrder order, IdempotencyKey key) {
            sentKey.set(key);
            return created;
        }

        @Override
        public io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails get(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails process(
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId id,
                io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey key) {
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

    private CreateOrderUseCase useCase() {
        return new CreateOrderUseCase(gateway, () -> "generated-key");
    }

    @Test
    void usesTheClientKey() {
        CreatedOrder result = useCase().execute(order("ref_1", "24.50", null, card("24.50")), "client-key");

        assertSame(created, result.order());
        assertEquals("client-key", result.idempotencyKey());
        assertEquals("client-key", sentKey.get().value());
    }

    @Test
    void generatesKeyWhenMissing() {
        CreatedOrder result = useCase().execute(order("ref_1", "24.50", null, card("24.50")), null);

        assertEquals("generated-key", result.idempotencyKey());
        assertEquals("generated-key", sentKey.get().value());
    }

    @Test
    void defaultGeneratorProducesUuid() {
        var useCase = new CreateOrderUseCase(gateway);
        useCase.execute(order("ref_1", "24.50", null, card("24.50")), " ");
        assertTrue(sentKey.get().value().matches("[0-9a-f-]{36}"), sentKey.get().value());
    }

    @Test
    void rejectsNullOrder() {
        assertThrows(InvalidOrderException.class, () -> useCase().execute(null, "k"));
        assertNull(sentKey.get());
    }
}
