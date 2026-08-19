package com.projeto.financeiro.ai.tools;

import java.math.BigDecimal;

import com.projeto.financeiro.ai.model.ToolResult;
import com.projeto.financeiro.dto.response.TransacaoResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.exception.InvalidOperationException;
import com.projeto.financeiro.exception.ResourceNotFoundException;
import com.projeto.financeiro.service.CategoriaService;
import com.projeto.financeiro.service.TransacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class TransacaoTools {

    private static final Logger log = LoggerFactory.getLogger(TransacaoTools.class);

    private final TransacaoService transacaoService;
    private final CategoriaService categoriaService;

    public TransacaoTools(TransacaoService transacaoService, CategoriaService categoriaService) {
        this.transacaoService = transacaoService;
        this.categoriaService = categoriaService;
    }

    @Tool(description = "Registra uma despesa real. A categoria só deve ser informada se o usuário a forneceu explicitamente; nunca inferir categoria pela descrição.")
    public ToolResult<TransacaoResponse> registrarDespesa(
            @ToolParam(description = "Descrição explicitamente informada pelo usuário") String descricao,
            @ToolParam(description = "Valor monetário positivo explicitamente informado pelo usuário") BigDecimal valor,
            @ToolParam(description = "Nome exato de uma categoria de DESPESA informada pelo usuário", required = false) String categoria) {

        log.info("Tool registrarDespesa executada; valor={}", valor);
        if (categoria == null || categoria.isBlank()) {
            return ToolResult.dadosAusentes("Informe a categoria da despesa para continuar.", "categoria");
        }
        try {
            Categoria categoriaReal = categoriaService.buscarPorNomeETipo(categoria, TipoTransacao.DESPESA);
            return ToolResult.sucesso(transacaoService.registrarDespesa(descricao, valor, categoriaReal.getId()));
        } catch (ResourceNotFoundException | BusinessException | InvalidOperationException ex) {
            return ToolResult.falha("OPERACAO_NAO_REALIZADA", ex.getMessage());
        }
    }

    @Tool(description = "Registra uma receita real. A categoria só deve ser informada se o usuário a forneceu explicitamente; nunca inventar uma categoria.")
    public ToolResult<TransacaoResponse> registrarReceita(
            @ToolParam(description = "Descrição explicitamente informada pelo usuário") String descricao,
            @ToolParam(description = "Valor monetário positivo explicitamente informado pelo usuário") BigDecimal valor,
            @ToolParam(description = "Nome exato de uma categoria de RECEITA informada pelo usuário", required = false) String categoria) {

        log.info("Tool registrarReceita executada; valor={}", valor);
        if (categoria == null || categoria.isBlank()) {
            return ToolResult.dadosAusentes("Informe a categoria da receita para continuar.", "categoria");
        }
        try {
            Categoria categoriaReal = categoriaService.buscarPorNomeETipo(categoria, TipoTransacao.RECEITA);
            return ToolResult.sucesso(transacaoService.registrarReceita(descricao, valor, categoriaReal.getId()));
        } catch (ResourceNotFoundException | BusinessException | InvalidOperationException ex) {
            return ToolResult.falha("OPERACAO_NAO_REALIZADA", ex.getMessage());
        }
    }
}
