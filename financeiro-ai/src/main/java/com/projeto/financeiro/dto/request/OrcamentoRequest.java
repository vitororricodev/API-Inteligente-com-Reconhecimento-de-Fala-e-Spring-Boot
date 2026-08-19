package com.projeto.financeiro.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record OrcamentoRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotNull @Positive BigDecimal valorLimite,
        @NotNull LocalDate dataInicio,
        @NotNull LocalDate dataFim,
        @NotNull Long categoriaId) {
}
