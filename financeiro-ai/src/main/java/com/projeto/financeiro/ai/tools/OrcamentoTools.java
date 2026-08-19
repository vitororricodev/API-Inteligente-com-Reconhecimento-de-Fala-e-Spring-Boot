package com.projeto.financeiro.ai.tools;

import com.projeto.financeiro.ai.model.ToolResult;
import com.projeto.financeiro.dto.response.ConsumoOrcamentoResponse;
import com.projeto.financeiro.dto.response.OrcamentoResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.Orcamento;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.exception.InvalidOperationException;
import com.projeto.financeiro.exception.ResourceNotFoundException;
import com.projeto.financeiro.mapper.OrcamentoMapper;
import com.projeto.financeiro.service.CategoriaService;
import com.projeto.financeiro.service.OrcamentoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class OrcamentoTools {

    private static final Logger log = LoggerFactory.getLogger(OrcamentoTools.class);

    private final OrcamentoService orcamentoService;
    private final CategoriaService categoriaService;
    private final OrcamentoMapper orcamentoMapper;

    public OrcamentoTools(
            OrcamentoService orcamentoService,
            CategoriaService categoriaService,
            OrcamentoMapper orcamentoMapper) {
        this.orcamentoService = orcamentoService;
        this.categoriaService = categoriaService;
        this.orcamentoMapper = orcamentoMapper;
    }

    @Tool(description = "Consulta o orçamento ativo real de uma categoria de despesa. Nunca inferir a categoria.")
    public ToolResult<OrcamentoResponse> consultarOrcamento(
            @ToolParam(description = "Nome exato da categoria de DESPESA informado pelo usuário", required = false) String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return ToolResult.dadosAusentes("Informe a categoria do orçamento.", "categoria");
        }
        log.info("Tool consultarOrcamento executada");
        try {
            Categoria categoriaReal = categoriaService.buscarPorNomeETipo(categoria, TipoTransacao.DESPESA);
            Orcamento orcamento = orcamentoService.buscarAtivoPorCategoria(categoriaReal.getId());
            return ToolResult.sucesso(orcamentoMapper.toResponse(orcamento));
        } catch (ResourceNotFoundException | BusinessException | InvalidOperationException ex) {
            return ToolResult.falha("ORCAMENTO_NAO_ENCONTRADO", ex.getMessage());
        }
    }

    @Tool(description = "Consulta o consumo e o saldo restante reais do orçamento ativo de uma categoria de despesa.")
    public ToolResult<ConsumoOrcamentoResponse> consultarSaldoOrcamento(
            @ToolParam(description = "Nome exato da categoria de DESPESA informado pelo usuário", required = false) String categoria) {
        if (categoria == null || categoria.isBlank()) {
            return ToolResult.dadosAusentes("Informe a categoria do orçamento.", "categoria");
        }
        log.info("Tool consultarSaldoOrcamento executada");
        try {
            Categoria categoriaReal = categoriaService.buscarPorNomeETipo(categoria, TipoTransacao.DESPESA);
            return ToolResult.sucesso(orcamentoService.consumoAtivoPorCategoria(categoriaReal.getId()));
        } catch (ResourceNotFoundException | BusinessException | InvalidOperationException ex) {
            return ToolResult.falha("ORCAMENTO_NAO_ENCONTRADO", ex.getMessage());
        }
    }
}
