package io.github.jefersonrodrigal.checkouttransparente.domain.model.paymentmethods;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Meio de pagamento disponível para a conta (GET /v1/payment_methods), ex.: visa, master, pix, bolbradesco.
 * Traz as regras de uso: tipo (payment_type_id), limites de valor, prazo de crédito, regras do cartão
 * (tamanho, código de segurança, BIN) e instituições financeiras.
 */
public record AvailablePaymentMethod(
        String id,
        String name,
        String paymentTypeId,
        String status,
        String secureThumbnail,
        String thumbnail,
        String deferredCapture,
        List<Settings> settings,
        List<String> additionalInfoNeeded,
        BigDecimal minAllowedAmount,
        BigDecimal maxAllowedAmount,
        Integer accreditationTime,
        List<FinancialInstitution> financialInstitutions,
        List<String> processingModes) {

    public AvailablePaymentMethod {
        settings = clean(settings);
        additionalInfoNeeded = clean(additionalInfoNeeded);
        financialInstitutions = clean(financialInstitutions);
        processingModes = clean(processingModes);
    }

    /** Listas nunca nulas e sem itens nulos (a documentação mostra exemplos como [null]). */
    private static <T> List<T> clean(List<T> values) {
        return values == null ? List.of() : values.stream().filter(Objects::nonNull).toList();
    }

    /** Regras do cartão: número, código de segurança e faixa de BIN que identifica a bandeira. */
    public record Settings(CardNumber cardNumber, SecurityCode securityCode, Bin bin) {
    }

    public record CardNumber(Integer length, String validation) {
    }

    /** mode: mandatory ou optional; cardLocation: back ou front. */
    public record SecurityCode(String mode, Integer length, String cardLocation) {
    }

    public record Bin(String pattern, String exclusionPattern, String installmentsPattern) {
    }

    public record FinancialInstitution(String id, String description) {
    }
}
