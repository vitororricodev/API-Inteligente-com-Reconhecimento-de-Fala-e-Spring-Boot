package com.projeto.financeiro.util;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

import com.projeto.financeiro.entity.enums.PeriodoRelativo;
import org.springframework.stereotype.Component;

@Component
public class DateRangeResolver {

    private final Clock clock;

    public DateRangeResolver(Clock clock) {
        this.clock = clock;
    }

    public DateRange resolve(PeriodoRelativo periodo) {
        LocalDate hoje = LocalDate.now(clock);
        return switch (periodo) {
            case HOJE -> new DateRange(hoje, hoje);
            case ONTEM -> new DateRange(hoje.minusDays(1), hoje.minusDays(1));
            case ESTE_MES -> {
                YearMonth mes = YearMonth.from(hoje);
                yield new DateRange(mes.atDay(1), mes.atEndOfMonth());
            }
            case MES_PASSADO -> {
                YearMonth mes = YearMonth.from(hoje).minusMonths(1);
                yield new DateRange(mes.atDay(1), mes.atEndOfMonth());
            }
            case ESTE_ANO -> new DateRange(hoje.withDayOfYear(1), hoje.withDayOfYear(hoje.lengthOfYear()));
        };
    }
}
