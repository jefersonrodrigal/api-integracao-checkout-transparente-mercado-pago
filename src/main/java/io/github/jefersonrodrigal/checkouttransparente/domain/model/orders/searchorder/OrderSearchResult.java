package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder;

import java.util.List;

/** Página de resultados da busca de orders. */
public record OrderSearchResult(List<FoundOrder> orders, Paging paging) {

    public OrderSearchResult {
        orders = orders == null ? List.of() : List.copyOf(orders);
    }

    /** total: orders encontradas; offset: itens pulados; limit: itens por página. */
    public record Paging(Long total, Long totalPages, Long offset, Long limit) {
    }
}
