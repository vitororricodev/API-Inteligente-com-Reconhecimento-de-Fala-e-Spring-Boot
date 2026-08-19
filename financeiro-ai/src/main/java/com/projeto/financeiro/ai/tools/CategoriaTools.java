package com.projeto.financeiro.ai.tools;

import java.util.List;

import com.projeto.financeiro.ai.model.ToolResult;
import com.projeto.financeiro.dto.response.CategoriaResponse;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.service.CategoriaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CategoriaTools {

    private static final Logger log = LoggerFactory.getLogger(CategoriaTools.class);
    private final CategoriaService categoriaService;

    public CategoriaTools(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @Tool(description = "Lista categorias reais cadastradas. Use quando o usuário pedir quais categorias existem.")
    public ToolResult<List<CategoriaResponse>> listarCategorias(
            @ToolParam(description = "Tipo de categoria: RECEITA ou DESPESA", required = false) TipoTransacao tipo) {
        log.info("Tool listarCategorias executada; tipo={}", tipo);
        List<CategoriaResponse> categorias = categoriaService.listar();
        if (tipo != null) {
            categorias = categorias.stream().filter(c -> c.tipo() == tipo).toList();
        }
        return ToolResult.sucesso(categorias);
    }
}
