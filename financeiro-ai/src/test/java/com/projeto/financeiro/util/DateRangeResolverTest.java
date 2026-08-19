package com.projeto.financeiro.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import com.projeto.financeiro.entity.enums.PeriodoRelativo;
import org.junit.jupiter.api.Test;

class DateRangeResolverTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-08-19T12:00:00Z"), ZoneId.of("America/Bahia"));
    private final DateRangeResolver resolver = new DateRangeResolver(clock);

    @Test
    void deveResolverEsteMesSemDependerDoLlm() {
        DateRange range = resolver.resolve(PeriodoRelativo.ESTE_MES);
        assertEquals("2026-08-01", range.inicio().toString());
        assertEquals("2026-08-31", range.fim().toString());
    }

    @Test
    void deveResolverMesPassado() {
        DateRange range = resolver.resolve(PeriodoRelativo.MES_PASSADO);
        assertEquals("2026-07-01", range.inicio().toString());
        assertEquals("2026-07-31", range.fim().toString());
    }
}
