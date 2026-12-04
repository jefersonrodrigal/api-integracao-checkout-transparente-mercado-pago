package io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchResult;

import java.time.Clock;

/**
 * Busca orders por período e filtros (GET /v1/orders do Mercado Pago).
 * Valida as regras que dependem da data atual antes de chamar o provedor.
 */
public class SearchOrdersUseCase {

    private final OrderGateway gateway;
    private final Clock clock;

    public SearchOrdersUseCase(OrderGateway gateway) {
        this(gateway, Clock.systemUTC());
    }

    public SearchOrdersUseCase(OrderGateway gateway, Clock clock) {
        this.gateway = gateway;
        this.clock = clock;
    }

    public OrderSearchResult execute(OrderSearchCriteria criteria) {
        if (criteria == null) {
            throw new InvalidOrderException("Filtros da busca são obrigatórios");
        }
        criteria.validateAt(clock.instant());
        return gateway.search(criteria);
    }
}
