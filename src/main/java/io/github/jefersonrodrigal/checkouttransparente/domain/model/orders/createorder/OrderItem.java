package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

import java.math.BigDecimal;

/** Item comprado. Enviar ajuda na aprovação do pagamento. */
public record OrderItem(
        String title,
        BigDecimal unitPrice,
        Integer quantity,
        String description,
        String externalCode,
        String pictureUrl,
        String categoryId,
        String type,
        Boolean warranty,
        String eventDate) {

    public OrderItem {
        Checks.maxLength(title, 150, "items[].title");
        Checks.maxLength(description, 100, "items[].description");
        Checks.require(unitPrice == null || Amounts.format(unitPrice).length() <= 18,
                "items[].unit_price aceita no máximo 18 caracteres");
        Checks.require(quantity == null || quantity >= 1, "items[].quantity deve ser maior que zero");
    }
}
