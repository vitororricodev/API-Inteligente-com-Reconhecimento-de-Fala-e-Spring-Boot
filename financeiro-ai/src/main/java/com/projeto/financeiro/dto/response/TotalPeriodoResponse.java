package com.projeto.financeiro.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TotalPeriodoResponse(BigDecimal total, LocalDate inicio, LocalDate fim) {
}
