package io.github.jefersonrodrigal.checkouttransparente.application.port.out;

import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.addtransaction.NewTransactions;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.IdempotencyKey;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.NewOrder;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder.Order;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.OrderRefund;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.refundorder.RefundRequest;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.PaymentMethodUpdate;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.updatetransaction.TransactionId;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;

/**
 * Porta de saída: quem cria, consulta, processa, captura, cancela, reembolsa, adiciona, atualiza e remove transações e busca orders de pagamento (implementada na infraestrutura).
 * Os métodos lançam {@link io.github.jefersonrodrigal.checkouttransparente.application.exception.PaymentProviderException}
 * quando o provedor recusa o pedido ou não responde.
 */
public interface OrderGateway {

    Order create(NewOrder order, IdempotencyKey idempotencyKey);

    OrderDetails get(OrderId id);

    /** Processa uma order em modo manual; a resposta tem os mesmos campos da consulta. */
    OrderDetails process(OrderId id, IdempotencyKey idempotencyKey);

    /** Cancela uma order (status created ou action_required) e suas transações; a resposta tem os mesmos campos da consulta. */
    OrderDetails cancel(OrderId id, IdempotencyKey idempotencyKey);

    /** Captura totalmente uma order autorizada (capture_mode manual); a resposta traz parte dos campos da consulta. */
    OrderDetails capture(OrderId id, IdempotencyKey idempotencyKey);

    /** Reembolsa uma order: total (sem transações) ou parcial (transação e valor). */
    OrderRefund refund(OrderId id, RefundRequest request, IdempotencyKey idempotencyKey);

    /** Adiciona pagamentos a uma order em modo manual; devolve os pagamentos criados. */
    java.util.List<Order.Payment> addTransactions(OrderId id, NewTransactions transactions, IdempotencyKey idempotencyKey);

    /** Atualiza o meio de pagamento de uma transação; devolve o meio de pagamento atualizado. */
    Order.MethodDetails updateTransaction(OrderId orderId, TransactionId transactionId, PaymentMethodUpdate update,
                                          IdempotencyKey idempotencyKey);

    /** Remove uma transação da order. O Mercado Pago responde 204, sem corpo. */
    void deleteTransaction(OrderId orderId, TransactionId transactionId);

    OrderSearchResult search(OrderSearchCriteria criteria);
}
