package com.projeto.financeiro.ai.tools;

import java.util.List;

import com.projeto.financeiro.ai.model.ToolResult;
import com.projeto.financeiro.dto.response.GastoCategoriaResponse;
import com.projeto.financeiro.dto.response.MaioresDespesasResponse;
import com.projeto.financeiro.dto.response.SaldoFinanceiroResponse;
import com.projeto.financeiro.dto.response.TotalPeriodoResponse;
import com.projeto.financeiro.dto.response.TransacaoResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.enums.PeriodoRelativo;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.exception.InvalidOperationException;
import com.projeto.financeiro.exception.ResourceNotFoundException;
import com.projeto.financeiro.service.CategoriaService;
import com.projeto.financeiro.service.ConsultaFinanceiraService;
import com.projeto.financeiro.service.TransacaoService;
import com.projeto.financeiro.util.DateRange;
import com.projeto.financeiro.util.DateRangeResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class ConsultaFinanceiraTools {

    private static final Logger log = LoggerFactory.getLogger(ConsultaFinanceiraTools.class);

    private final ConsultaFinanceiraService consultaService;
    private final TransacaoService transacaoService;
    private final CategoriaService categoriaService;
    private final DateRangeResolver dateRangeResolver;

    public ConsultaFinanceiraTools(
            ConsultaFinanceiraService consultaService,
            TransacaoService transacaoService,
            CategoriaService categoriaService,
            DateRangeResolver dateRangeResolver) {
        this.consultaService = consultaService;
        this.transacaoService = transacaoService;
        this.categoriaService = categoriaService;
        this.dateRangeResolver = dateRangeResolver;
    }

    @Tool(description = "Consulta o total real de despesas em um período relativo explicitamente informado pelo usuário.")
    public ToolResult<TotalPeriodoResponse> consultarTotalDespesas(
            @ToolParam(description = "HOJE, ONTEM, ESTE_MES, MES_PASSADO ou ESTE_ANO", required = false) PeriodoRelativo periodo) {
        if (periodo == null) {
            return ToolResult.dadosAusentes("Informe o período da consulta.", "periodo");
        }
        log.info("Tool consultarTotalDespesas executada; periodo={}", periodo);
        DateRange range = dateRangeResolver.resolve(periodo);
        return ToolResult.sucesso(consultaService.totalDespesas(range.inicio(), range.fim()));
    }

    @Tool(description = "Consulta o total real de receitas em um período relativo explicitamente informado pelo usuário.")
    public ToolResult<TotalPeriodoResponse> consultarTotalReceitas(
            @ToolParam(description = "HOJE, ONTEM, ESTE_MES, MES_PASSADO ou ESTE_ANO", required = false) PeriodoRelativo periodo) {
        if (periodo == null) {
            return ToolResult.dadosAusentes("Informe o período da consulta.", "periodo");
        }
        log.info("Tool consultarTotalReceitas executada; periodo={}", periodo);
        DateRange range = dateRangeResolver.resolve(periodo);
        return ToolResult.sucesso(consultaService.totalReceitas(range.inicio(), range.fim()));
    }

    @Tool(description = "Lista despesas reais. Se o usuário não informar período, consulta todo o histórico. Se não informar categoria, consulta todas as categorias.")
    public ToolResult<List<TransacaoResponse>> consultarDespesas(
            @ToolParam(description = "HOJE, ONTEM, ESTE_MES, MES_PASSADO ou ESTE_ANO", required = false) PeriodoRelativo periodo,
            @ToolParam(description = "Nome exato de uma categoria de DESPESA; omita quando o usuário não especificar", required = false) String categoria) {
        return consultarTransacoes(TipoTransacao.DESPESA, periodo, categoria);
    }

    @Tool(description = "Lista receitas reais. Se o usuário não informar período, consulta todo o histórico. Se não informar categoria, consulta todas as categorias.")
    public ToolResult<List<TransacaoResponse>> consultarReceitas(
            @ToolParam(description = "HOJE, ONTEM, ESTE_MES, MES_PASSADO ou ESTE_ANO", required = false) PeriodoRelativo periodo,
            @ToolParam(description = "Nome exato de uma categoria de RECEITA; omita quando o usuário não especificar", required = false) String categoria) {
        return consultarTransacoes(TipoTransacao.RECEITA, periodo, categoria);
    }

    @Tool(description = "Consulta o saldo financeiro real (receitas menos despesas) em um período relativo explicitamente informado pelo usuário.")
    public ToolResult<SaldoFinanceiroResponse> consultarSaldo(
            @ToolParam(description = "HOJE, ONTEM, ESTE_MES, MES_PASSADO ou ESTE_ANO", required = false) PeriodoRelativo periodo) {
        if (periodo == null) {
            return ToolResult.dadosAusentes("Informe o período da consulta.", "periodo");
        }
        log.info("Tool consultarSaldo executada; periodo={}", periodo);
        DateRange range = dateRangeResolver.resolve(periodo);
        return ToolResult.sucesso(consultaService.saldo(range.inicio(), range.fim()));
    }

    @Tool(description = "Consulta o gasto real de uma categoria de despesa. Se não houver período, a aplicação consulta todo o histórico; nunca invente um período ou uma categoria.")
    public ToolResult<GastoCategoriaResponse> consultarGastosPorCategoria(
            @ToolParam(description = "Nome exato da categoria de DESPESA informado pelo usuário", required = false) String categoria,
            @ToolParam(description = "HOJE, ONTEM, ESTE_MES, MES_PASSADO ou ESTE_ANO; omita para todo o histórico", required = false) PeriodoRelativo periodo) {
        if (categoria == null || categoria.isBlank()) {
            return ToolResult.dadosAusentes("Informe a categoria da consulta.", "categoria");
        }
        log.info("Tool consultarGastosPorCategoria executada; periodo={}", periodo);
        try {
            Categoria categoriaReal = categoriaService.buscarPorNomeETipo(categoria, TipoTransacao.DESPESA);
            if (periodo == null) {
                return ToolResult.sucesso(
                        "Consulta realizada sobre todo o histórico disponível.",
                        consultaService.gastosPorCategoriaHistorico(categoriaReal.getId()));
            }
            DateRange range = dateRangeResolver.resolve(periodo);
            return ToolResult.sucesso(
                    consultaService.gastosPorCategoria(categoriaReal.getId(), range.inicio(), range.fim()));
        } catch (ResourceNotFoundException | BusinessException | InvalidOperationException ex) {
            return ToolResult.falha("CONSULTA_NAO_REALIZADA", ex.getMessage());
        }
    }

    @Tool(description = "Consulta as maiores despesas reais. Se não houver período, consulta todo o histórico. O limite padrão é 5, definido pela aplicação.")
    public ToolResult<MaioresDespesasResponse> consultarMaioresDespesas(
            @ToolParam(description = "HOJE, ONTEM, ESTE_MES, MES_PASSADO ou ESTE_ANO; omita para todo o histórico", required = false) PeriodoRelativo periodo,
            @ToolParam(description = "Quantidade de despesas entre 1 e 50; se omitido a aplicação usa 5", required = false) Integer limite) {
        int limiteEfetivo = limite == null ? 5 : limite;
        log.info("Tool consultarMaioresDespesas executada; periodo={}, limite={}", periodo, limiteEfetivo);
        try {
            if (periodo == null) {
                return ToolResult.sucesso(
                        "Consulta realizada sobre todo o histórico disponível.",
                        consultaService.maioresDespesasHistorico(limiteEfetivo));
            }
            DateRange range = dateRangeResolver.resolve(periodo);
            return ToolResult.sucesso(
                    consultaService.maioresDespesas(range.inicio(), range.fim(), limiteEfetivo));
        } catch (BusinessException ex) {
            return ToolResult.falha("CONSULTA_NAO_REALIZADA", ex.getMessage());
        }
    }

    private ToolResult<List<TransacaoResponse>> consultarTransacoes(
            TipoTransacao tipo,
            PeriodoRelativo periodo,
            String categoria) {
        try {
            Long categoriaId = null;
            if (categoria != null && !categoria.isBlank()) {
                categoriaId = categoriaService.buscarPorNomeETipo(categoria, tipo).getId();
            }
            if (periodo == null) {
                return ToolResult.sucesso(
                        "Consulta realizada sobre todo o histórico disponível.",
                        transacaoService.consultar(tipo, null, null, categoriaId));
            }
            DateRange range = dateRangeResolver.resolve(periodo);
            return ToolResult.sucesso(
                    transacaoService.consultar(tipo, range.inicio(), range.fim(), categoriaId));
        } catch (ResourceNotFoundException | BusinessException | InvalidOperationException ex) {
            return ToolResult.falha("CONSULTA_NAO_REALIZADA", ex.getMessage());
        }
    }
}
