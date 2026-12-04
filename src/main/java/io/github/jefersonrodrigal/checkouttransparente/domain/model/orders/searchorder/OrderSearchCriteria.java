package io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

/**
 * Filtros do GET /v1/orders, com as regras da documentação:
 * <ul>
 *   <li>begin_date e end_date obrigatórios, em RFC 3339 (ex.: 2025-01-01T00:00:00Z);</li>
 *   <li>begin_date &lt;= end_date e intervalo de no máximo 30 dias (720 horas, não mês de calendário);</li>
 *   <li>begin_date não pode estar no futuro; end_date não pode ter mais de 5 anos (ver {@link #validateAt});</li>
 *   <li>external_reference: até 64 caracteres, letras, números, "-" e "_";</li>
 *   <li>type: apenas "online"; page &gt;= 1; page_size entre 1 e 100 (padrão 20).</li>
 * </ul>
 * status, status_detail, payment_method_id e payment_method_type são repassados como texto:
 * o Mercado Pago valida os valores e pode aceitar novos.
 */
public record OrderSearchCriteria(
        OffsetDateTime beginDate,
        OffsetDateTime endDate,
        String externalReference,
        String type,
        String status,
        String statusDetail,
        String paymentMethodId,
        String paymentMethodType,
        Integer page,
        Integer pageSize,
        SortBy sortBy,
        SortOrder sortOrder) {

    public static final Duration MAX_INTERVAL = Duration.ofHours(720);
    public static final int MAX_PAGE_SIZE = 100;
    public static final int MAX_YEARS_BACK = 5;

    public OrderSearchCriteria {
        require(beginDate != null, "begin_date é obrigatório");
        require(endDate != null, "end_date é obrigatório");
        require(!beginDate.isAfter(endDate), "begin_date não pode ser posterior a end_date");
        require(Duration.between(beginDate, endDate).compareTo(MAX_INTERVAL) <= 0,
                "O intervalo entre begin_date e end_date deve ser de no máximo 30 dias (720 horas)");
        require(isBlank(externalReference) || externalReference.matches("[A-Za-z0-9_-]{1,64}"),
                "external_reference aceita até 64 caracteres: letras, números, '-' e '_'");
        require(isBlank(type) || "online".equals(type), "type inválido. Valor aceito: online");
        require(page == null || page >= 1, "page deve ser maior ou igual a 1");
        require(pageSize == null || (pageSize >= 1 && pageSize <= MAX_PAGE_SIZE),
                "page_size deve estar entre 1 e " + MAX_PAGE_SIZE);
        externalReference = blankToNull(externalReference);
        type = blankToNull(type);
        status = blankToNull(status);
        statusDetail = blankToNull(statusDetail);
        paymentMethodId = blankToNull(paymentMethodId);
        paymentMethodType = blankToNull(paymentMethodType);
    }

    /** Regras que dependem do momento da busca. */
    public void validateAt(Instant now) {
        require(!beginDate.toInstant().isAfter(now), "begin_date não pode estar no futuro");
        Instant limit = now.atOffset(ZoneOffset.UTC).minusYears(MAX_YEARS_BACK).toInstant();
        require(!endDate.toInstant().isBefore(limit), "end_date não pode ter mais de " + MAX_YEARS_BACK + " anos");
    }

    /** Converte texto RFC 3339 (ex.: 2025-01-01T00:00:00Z ou 2025-01-01T00:00:00-03:00). */
    public static OffsetDateTime parseDate(String raw, String field) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            return OffsetDateTime.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new InvalidOrderException(field + " deve estar no formato RFC 3339, ex.: 2025-01-01T00:00:00Z");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new InvalidOrderException(message);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String blankToNull(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
