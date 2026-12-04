package io.github.jefersonrodrigal.checkouttransparente.domain.model.identificationtypes;

/**
 * Tipo de documento aceito no país da conta (GET /v1/identification_types), ex.: CPF e CNPJ no Brasil.
 * O id é o valor de payer.identification.type ao criar a order; type (ex.: number) e o tamanho mínimo e
 * máximo servem para validar o número do documento no checkout.
 */
public record IdentificationType(String id, String name, String type, Integer minLength, Integer maxLength) {

    /** Confere o tamanho do número do documento com os limites informados (limites ausentes não restringem). */
    public boolean acceptsLength(String number) {
        if (number == null) {
            return false;
        }
        int length = number.length();
        return (minLength == null || length >= minLength) && (maxLength == null || length <= maxLength);
    }
}
