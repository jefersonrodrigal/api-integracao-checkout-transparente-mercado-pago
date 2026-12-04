package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderDetails;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.getorder.OrderId;

/** Consulta todos os dados de uma order pelo id devolvido na criação (GET /v1/orders/{id}). */
public class GetOrderUseCase {

    private final OrderGateway gateway;

    public GetOrderUseCase(OrderGateway gateway) {
        this.gateway = gateway;
    }

    /** @param id id da order; vazio ou com caracteres inválidos lança InvalidOrderException */
    public OrderDetails execute(String id) {
        return gateway.get(new OrderId(id));
    }
}
