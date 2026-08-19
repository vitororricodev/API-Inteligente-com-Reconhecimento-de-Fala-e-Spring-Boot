package com.projeto.financeiro.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.projeto.financeiro.entity.enums.TipoTransacao;

public record TransacaoResponse(
        Long id,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        TipoTransacao tipo,
        CategoriaResponse categoria) {
}
