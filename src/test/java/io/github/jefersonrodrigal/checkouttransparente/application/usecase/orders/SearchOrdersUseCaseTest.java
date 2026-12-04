package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.SearchOrdersUseCase;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SearchOrdersUseCaseTest {

    private final AtomicReference<OrderSearchCriteria> sent = new AtomicReference<>();
    private final OrderSearchResult result = new OrderSearchResult(List.of(), null);
    private final SearchOrdersUseCase useCase = new SearchOrdersUseCase(new OrderGateway() {
        @Override
        public Order create(NewOrder order, IdempotencyKey idempotencyKey) {
            throw new UnsupportedOperationException();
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
            sent.set(criteria);
            return result;
        }
    }, Clock.fixed(Instant.parse("2026-12-04T12:00:00Z"), ZoneOffset.UTC));

    private static OrderSearchCriteria criteria(String begin, String end) {
        return new OrderSearchCriteria(OffsetDateTime.parse(begin), OffsetDateTime.parse(end),
                null, null, null, null, null, null, null, null, null, null);
    }

    @Test
    void searchesWithValidCriteria() {
        var criteria = criteria("2026-11-20T00:00:00Z", "2026-12-04T00:00:00Z");
        assertSame(result, useCase.execute(criteria));
        assertSame(criteria, sent.get());
    }

    @Test
    void rejectsBeginDateInTheFutureWithoutCallingGateway() {
        assertThrows(InvalidOrderException.class,
                () -> useCase.execute(criteria("2026-12-05T00:00:00Z", "2026-12-06T00:00:00Z")));
        assertNull(sent.get());
    }

    @Test
    void rejectsNullCriteria() {
        assertThrows(InvalidOrderException.class, () -> useCase.execute(null));
    }
}
