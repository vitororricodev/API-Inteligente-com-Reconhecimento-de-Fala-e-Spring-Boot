package com.projeto.financeiro.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SaldoFinanceiroResponse(
        BigDecimal receitas,
        BigDecimal despesas,
        BigDecimal saldo,
        LocalDate inicio,
        LocalDate fim) {
}
