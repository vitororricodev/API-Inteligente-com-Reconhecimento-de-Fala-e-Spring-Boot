package com.projeto.financeiro.mapper;

import com.projeto.financeiro.dto.response.CategoriaResponse;
import com.projeto.financeiro.entity.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.getTipo());
    }
}
