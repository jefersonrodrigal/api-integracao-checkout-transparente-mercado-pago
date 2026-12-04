package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.dto.RefundedOrder;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.RefundOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class RefundOrderUseCaseTest {

    private final AtomicReference<OrderId> sentId = new AtomicReference<>();
    private final AtomicReference<IdempotencyKey> sentKey = new AtomicReference<>();
    private final AtomicReference<RefundRequest> sentRequest = new AtomicReference<>();
    private final OrderRefund refund = new OrderRefund("ORD1", "processed", "refunded", List.of(
            new OrderRefund.Refund("REF1", "PAY1", "ref", new BigDecimal("24.50"), "processed", null)));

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
            sentId.set(id);
            sentKey.set(key);
            sentRequest.set(request);
            return refund;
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
    void fullRefundWhenRequestIsMissing() {
        RefundedOrder result = new RefundOrderUseCase(gateway, () -> "generated").execute("ORD1", null, "client-key");

        assertSame(refund, result.refund());
        assertEquals("client-key", result.idempotencyKey());
        assertEquals("client-key", sentKey.get().value());
        assertEquals("ORD1", sentId.get().value());
        assertTrue(sentRequest.get().isFull());
    }

    @Test
    void partialRefundKeepsTransactionAndAmount() {
        var request = new RefundRequest(List.of(
                new RefundRequest.Item(new TransactionId("PAY1"), new BigDecimal("10.00"))));

        new RefundOrderUseCase(gateway).execute("ORD1", request, null);

        assertFalse(sentRequest.get().isFull());
        assertEquals("PAY1", sentRequest.get().transactions().get(0).id().value());
        assertEquals(new BigDecimal("10.00"), sentRequest.get().transactions().get(0).amount());
    }

    @Test
    void generatesUuidWhenKeyIsMissing() {
        RefundedOrder result = new RefundOrderUseCase(gateway).execute("ORD1", null, " ");
        assertTrue(result.idempotencyKey().matches("[0-9a-f-]{36}"), result.idempotencyKey());
        assertEquals(result.idempotencyKey(), sentKey.get().value());
    }

    @Test
    void rejectsInvalidIdOrKeyWithoutCallingGateway() {
        var useCase = new RefundOrderUseCase(gateway);
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD/1", null, "k"));
        assertThrows(InvalidOrderException.class, () -> useCase.execute("ORD1", null, "k".repeat(129)));
        assertNull(sentId.get());
    }
}
