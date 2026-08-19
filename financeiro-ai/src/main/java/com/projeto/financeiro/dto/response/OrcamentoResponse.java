package com.projeto.financeiro.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrcamentoResponse(
        Long id,
        String nome,
        BigDecimal valorLimite,
        LocalDate dataInicio,
        LocalDate dataFim,
        CategoriaResponse categoria) {
}
