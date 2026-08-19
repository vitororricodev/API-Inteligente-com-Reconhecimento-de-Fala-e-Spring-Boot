package com.projeto.financeiro.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GastoCategoriaResponse(
        Long categoriaId,
        String categoria,
        BigDecimal total,
        LocalDate inicio,
        LocalDate fim) {
}
