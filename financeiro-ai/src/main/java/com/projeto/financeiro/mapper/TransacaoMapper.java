package com.projeto.financeiro.mapper;

import com.projeto.financeiro.dto.response.TransacaoResponse;
import com.projeto.financeiro.entity.Transacao;
import org.springframework.stereotype.Component;

@Component
public class TransacaoMapper {

    private final CategoriaMapper categoriaMapper;

    public TransacaoMapper(CategoriaMapper categoriaMapper) {
        this.categoriaMapper = categoriaMapper;
    }

    public TransacaoResponse toResponse(Transacao transacao) {
        return new TransacaoResponse(
                transacao.getId(),
                transacao.getDescricao(),
                transacao.getValor(),
                transacao.getData(),
                transacao.getTipo(),
                categoriaMapper.toResponse(transacao.getCategoria()));
    }
}
