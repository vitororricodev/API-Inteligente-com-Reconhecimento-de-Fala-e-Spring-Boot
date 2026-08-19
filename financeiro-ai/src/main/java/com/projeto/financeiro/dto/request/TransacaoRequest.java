package com.projeto.financeiro.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TransacaoRequest(
        @NotBlank @Size(max = 180) String descricao,
        @NotNull @Positive BigDecimal valor,
        LocalDate data,
        @NotNull Long categoriaId) {
}
