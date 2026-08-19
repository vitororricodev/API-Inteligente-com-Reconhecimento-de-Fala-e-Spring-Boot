package com.projeto.financeiro.mapper;

import com.projeto.financeiro.dto.response.OrcamentoResponse;
import com.projeto.financeiro.entity.Orcamento;
import org.springframework.stereotype.Component;

@Component
public class OrcamentoMapper {

    private final CategoriaMapper categoriaMapper;

    public OrcamentoMapper(CategoriaMapper categoriaMapper) {
        this.categoriaMapper = categoriaMapper;
    }

    public OrcamentoResponse toResponse(Orcamento orcamento) {
        return new OrcamentoResponse(
                orcamento.getId(),
                orcamento.getNome(),
                orcamento.getValorLimite(),
                orcamento.getDataInicio(),
                orcamento.getDataFim(),
                categoriaMapper.toResponse(orcamento.getCategoria()));
    }
}
