package com.projeto.financeiro.dto.response;

import java.time.LocalDate;
import java.util.List;

public record MaioresDespesasResponse(
        List<TransacaoResponse> despesas,
        LocalDate inicio,
        LocalDate fim) {
}
