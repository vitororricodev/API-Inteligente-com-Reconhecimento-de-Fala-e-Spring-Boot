package com.projeto.financeiro.dto.response;

import com.projeto.financeiro.entity.enums.TipoTransacao;

public record CategoriaResponse(Long id, String nome, TipoTransacao tipo) {
}
