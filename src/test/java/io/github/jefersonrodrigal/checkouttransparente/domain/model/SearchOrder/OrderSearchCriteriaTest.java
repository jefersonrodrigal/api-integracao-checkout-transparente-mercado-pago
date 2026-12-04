package io.github.jefersonrodrigal.checkouttransparente.domain.model.SearchOrder;

import io.github.jefersonrodrigal.checkouttransparente.domain.exception.InvalidOrderException;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.OrderSearchCriteria;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.SortBy;
import io.github.jefersonrodrigal.checkouttransparente.domain.model.orders.searchorder.SortOrder;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrderSearchCriteriaTest {

    static final OffsetDateTime BEGIN = OffsetDateTime.parse("2026-11-20T00:00:00Z");
    static final OffsetDateTime END = OffsetDateTime.parse("2026-12-04T00:00:00Z");
    static final Instant NOW = Instant.parse("2026-12-04T12:00:00Z");

    static OrderSearchCriteria criteria(OffsetDateTime begin, OffsetDateTime end) {
        return new OrderSearchCriteria(begin, end, null, null, null, null, null, null, null, null, null, null);
    }

    private static String error(Runnable action) {
        return assertThrows(InvalidOrderException.class, action::run).getMessage();
    }

    @Test
    void acceptsValidCriteriaAndNormalizesBlanks() {
        var c = new OrderSearchCriteria(BEGIN, END, "ref_1", "online", "processed", " ", "pix", "bank_transfer",
                1, 100, SortBy.LAST_UPDATED_DATE, SortOrder.ASC);
        assertNull(c.statusDetail());
        assertDoesNotThrow(() -> c.validateAt(NOW));
    }

    @Test
    void datesAreRequired() {
        assertEquals("begin_date é obrigatório", error(() -> criteria(null, END)));
        assertEquals("end_date é obrigatório", error(() -> criteria(BEGIN, null)));
    }

    @Test
    void beginMustNotBeAfterEnd() {
        assertEquals("begin_date não pode ser posterior a end_date", error(() -> criteria(END, BEGIN)));
    }

    @Test
    void intervalIsAtMost720Hours() {
        assertDoesNotThrow(() -> criteria(BEGIN, BEGIN.plusHours(720)));
        assertTrue(error(() -> criteria(BEGIN, BEGIN.plusHours(720).plusSeconds(1))).contains("30 dias"));
    }

    @Test
    void comparesInstantsAcrossOffsets() {
        // 2026-11-20T00:00-03:00 = 03:00Z; 720 h depois = 2026-12-20T03:00Z
        var begin = OffsetDateTime.parse("2026-11-20T00:00:00-03:00");
        assertDoesNotThrow(() -> criteria(begin, OffsetDateTime.parse("2026-12-20T03:00:00Z")));
    }

    @Test
    void beginCannotBeInTheFuture() {
        var future = criteria(NOW.atOffset(java.time.ZoneOffset.UTC).plusMinutes(1),
                NOW.atOffset(java.time.ZoneOffset.UTC).plusHours(1));
        assertEquals("begin_date não pode estar no futuro", error(() -> future.validateAt(NOW)));
    }

    @Test
    void endCannotBeOlderThanFiveYears() {
        var old = criteria(OffsetDateTime.parse("2021-11-01T00:00:00Z"), OffsetDateTime.parse("2021-11-30T00:00:00Z"));
        assertEquals("end_date não pode ter mais de 5 anos", error(() -> old.validateAt(NOW)));
    }

    @Test
    void validatesPagination() {
        assertTrue(error(() -> new OrderSearchCriteria(BEGIN, END, null, null, null, null, null, null,
                0, null, null, null)).startsWith("page deve"));
        assertTrue(error(() -> new OrderSearchCriteria(BEGIN, END, null, null, null, null, null, null,
                null, 101, null, null)).startsWith("page_size deve estar entre 1 e 100"));
    }

    @Test
    void validatesExternalReferenceAndType() {
        assertTrue(error(() -> new OrderSearchCriteria(BEGIN, END, "ref@1", null, null, null, null, null,
                null, null, null, null)).startsWith("external_reference"));
        assertEquals("type inválido. Valor aceito: online", error(() -> new OrderSearchCriteria(BEGIN, END, null,
                "point", null, null, null, null, null, null, null, null)));
    }

    @Test
    void parsesRfc3339AndRejectsOtherFormats() {
        assertEquals(BEGIN.toInstant(), OrderSearchCriteria.parseDate("2026-11-20T00:00:00Z", "begin_date").toInstant());
        assertNull(OrderSearchCriteria.parseDate(" ", "begin_date"));
        assertTrue(error(() -> OrderSearchCriteria.parseDate("20/11/2026", "begin_date")).contains("RFC 3339"));
    }

    @Test
    void sortValuesAreValidated() {
        assertEquals(SortBy.CREATED_DATE, SortBy.fromValue("created_date"));
        assertEquals(SortOrder.DESC, SortOrder.fromValue("desc"));
        assertTrue(error(() -> SortOrder.fromValue("down")).contains("asc, desc"));
    }
}
