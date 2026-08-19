package com.projeto.financeiro.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.projeto.financeiro.dto.response.GastoCategoriaResponse;
import com.projeto.financeiro.dto.response.MaioresDespesasResponse;
import com.projeto.financeiro.dto.response.SaldoFinanceiroResponse;
import com.projeto.financeiro.dto.response.TotalPeriodoResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.Transacao;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.mapper.TransacaoMapper;
import com.projeto.financeiro.repository.TransacaoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaFinanceiraService {

    private final TransacaoRepository transacaoRepository;
    private final CategoriaService categoriaService;
    private final TransacaoMapper transacaoMapper;

    public ConsultaFinanceiraService(
            TransacaoRepository transacaoRepository,
            CategoriaService categoriaService,
            TransacaoMapper transacaoMapper) {
        this.transacaoRepository = transacaoRepository;
        this.categoriaService = categoriaService;
        this.transacaoMapper = transacaoMapper;
    }

    @Transactional(readOnly = true)
    public TotalPeriodoResponse totalDespesas(LocalDate inicio, LocalDate fim) {
        validarPeriodoObrigatorio(inicio, fim);
        BigDecimal total = transacaoRepository.somarPorTipoEPeriodo(TipoTransacao.DESPESA, inicio, fim);
        return new TotalPeriodoResponse(total, inicio, fim);
    }

    @Transactional(readOnly = true)
    public TotalPeriodoResponse totalReceitas(LocalDate inicio, LocalDate fim) {
        validarPeriodoObrigatorio(inicio, fim);
        BigDecimal total = transacaoRepository.somarPorTipoEPeriodo(TipoTransacao.RECEITA, inicio, fim);
        return new TotalPeriodoResponse(total, inicio, fim);
    }

    @Transactional(readOnly = true)
    public GastoCategoriaResponse gastosPorCategoriaHistorico(Long categoriaId) {
        Categoria categoria = categoriaService.buscarEntidade(categoriaId);
        if (categoria.getTipo() != TipoTransacao.DESPESA) {
            throw new BusinessException("A categoria informada não é uma categoria de despesa.");
        }
        BigDecimal total = transacaoRepository.somarPorTipoECategoria(TipoTransacao.DESPESA, categoriaId);
        return new GastoCategoriaResponse(categoria.getId(), categoria.getNome(), total, null, null);
    }

    @Transactional(readOnly = true)
    public GastoCategoriaResponse gastosPorCategoria(Long categoriaId, LocalDate inicio, LocalDate fim) {
        validarPeriodoObrigatorio(inicio, fim);
        Categoria categoria = categoriaService.buscarEntidade(categoriaId);
        if (categoria.getTipo() != TipoTransacao.DESPESA) {
            throw new BusinessException("A categoria informada não é uma categoria de despesa.");
        }
        BigDecimal total = transacaoRepository.somarPorTipoCategoriaEPeriodo(
                TipoTransacao.DESPESA, categoriaId, inicio, fim);
        return new GastoCategoriaResponse(categoria.getId(), categoria.getNome(), total, inicio, fim);
    }

    @Transactional(readOnly = true)
    public SaldoFinanceiroResponse saldo(LocalDate inicio, LocalDate fim) {
        validarPeriodoObrigatorio(inicio, fim);
        BigDecimal receitas = transacaoRepository.somarPorTipoEPeriodo(TipoTransacao.RECEITA, inicio, fim);
        BigDecimal despesas = transacaoRepository.somarPorTipoEPeriodo(TipoTransacao.DESPESA, inicio, fim);
        return new SaldoFinanceiroResponse(receitas, despesas, receitas.subtract(despesas), inicio, fim);
    }

    @Transactional(readOnly = true)
    public MaioresDespesasResponse maioresDespesasHistorico(int limite) {
        if (limite < 1 || limite > 50) {
            throw new BusinessException("O limite deve estar entre 1 e 50.");
        }
        List<Transacao> transacoes = transacaoRepository.findByTipoOrderByValorDesc(
                TipoTransacao.DESPESA, PageRequest.of(0, limite));
        return new MaioresDespesasResponse(
                transacoes.stream().map(transacaoMapper::toResponse).toList(),
                null,
                null);
    }

    @Transactional(readOnly = true)
    public MaioresDespesasResponse maioresDespesas(LocalDate inicio, LocalDate fim, int limite) {
        validarPeriodoObrigatorio(inicio, fim);
        if (limite < 1 || limite > 50) {
            throw new BusinessException("O limite deve estar entre 1 e 50.");
        }
        List<Transacao> transacoes = transacaoRepository.findByTipoAndDataBetweenOrderByValorDesc(
                TipoTransacao.DESPESA, inicio, fim, PageRequest.of(0, limite));
        return new MaioresDespesasResponse(
                transacoes.stream().map(transacaoMapper::toResponse).toList(),
                inicio,
                fim);
    }

    private void validarPeriodoObrigatorio(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new BusinessException("O período inicial e final são obrigatórios.");
        }
        if (inicio.isAfter(fim)) {
            throw new BusinessException("A data inicial não pode ser posterior à data final.");
        }
    }
}
