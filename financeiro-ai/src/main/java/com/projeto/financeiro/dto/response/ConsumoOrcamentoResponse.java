package com.projeto.financeiro.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConsumoOrcamentoResponse(
        Long orcamentoId,
        String nome,
        String categoria,
        BigDecimal valorLimite,
        BigDecimal valorConsumido,
        BigDecimal saldoRestante,
        boolean excedido,
        LocalDate dataInicio,
        LocalDate dataFim) {
}
