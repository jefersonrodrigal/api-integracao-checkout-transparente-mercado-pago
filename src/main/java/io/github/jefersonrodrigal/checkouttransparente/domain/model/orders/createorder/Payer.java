package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.createorder;

/** Dados do pagador. O que é obrigatório depende do meio de pagamento (ver NewOrder). */
public record Payer(
        String email,
        EntityType entityType,
        String firstName,
        String lastName,
        Identification identification,
        Phone phone,
        Address address) {

    /** Documento do pagador (ex.: type = CPF). */
    public record Identification(String type, String number) {
    }

    public record Phone(String areaCode, String number) {
    }

    @Override
    public String toString() {
        return "Payer[email=***, entityType=" + entityType + "]";
    }
}
