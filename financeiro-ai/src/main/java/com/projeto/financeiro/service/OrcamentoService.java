package com.projeto.financeiro.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import com.projeto.financeiro.dto.request.OrcamentoRequest;
import com.projeto.financeiro.dto.response.ConsumoOrcamentoResponse;
import com.projeto.financeiro.dto.response.OrcamentoResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.Orcamento;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.exception.InvalidOperationException;
import com.projeto.financeiro.exception.ResourceNotFoundException;
import com.projeto.financeiro.mapper.OrcamentoMapper;
import com.projeto.financeiro.repository.OrcamentoRepository;
import com.projeto.financeiro.repository.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrcamentoService {

    private static final Logger log = LoggerFactory.getLogger(OrcamentoService.class);

    private final OrcamentoRepository orcamentoRepository;
    private final TransacaoRepository transacaoRepository;
    private final CategoriaService categoriaService;
    private final OrcamentoMapper orcamentoMapper;
    private final Clock clock;

    public OrcamentoService(
            OrcamentoRepository orcamentoRepository,
            TransacaoRepository transacaoRepository,
            CategoriaService categoriaService,
            OrcamentoMapper orcamentoMapper,
            Clock clock) {
        this.orcamentoRepository = orcamentoRepository;
        this.transacaoRepository = transacaoRepository;
        this.categoriaService = categoriaService;
        this.orcamentoMapper = orcamentoMapper;
        this.clock = clock;
    }

    @Transactional
    public OrcamentoResponse criar(OrcamentoRequest request) {
        Categoria categoria = validarRequest(request, null);
        Orcamento orcamento = new Orcamento(
                request.nome().trim(),
                request.valorLimite(),
                request.dataInicio(),
                request.dataFim(),
                categoria);
        Orcamento salvo = orcamentoRepository.save(orcamento);
        log.info("Orçamento criado: id={}, categoriaId={}", salvo.getId(), categoria.getId());
        return orcamentoMapper.toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<OrcamentoResponse> listar() {
        return orcamentoRepository.findAll().stream().map(orcamentoMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrcamentoResponse buscar(Long id) {
        return orcamentoMapper.toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Orcamento buscarEntidade(Long id) {
        return orcamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado."));
    }

    @Transactional(readOnly = true)
    public Orcamento buscarAtivoPorCategoria(Long categoriaId) {
        LocalDate hoje = LocalDate.now(clock);
        return orcamentoRepository
                .findByCategoriaIdAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(categoriaId, hoje, hoje)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Não existe orçamento ativo para a categoria informada."));
    }

    @Transactional
    public OrcamentoResponse alterar(Long id, OrcamentoRequest request) {
        Orcamento orcamento = buscarEntidade(id);
        Categoria categoria = validarRequest(request, id);
        orcamento.setNome(request.nome().trim());
        orcamento.setValorLimite(request.valorLimite());
        orcamento.setDataInicio(request.dataInicio());
        orcamento.setDataFim(request.dataFim());
        orcamento.setCategoria(categoria);
        Orcamento salvo = orcamentoRepository.save(orcamento);
        log.info("Orçamento alterado: id={}", id);
        return orcamentoMapper.toResponse(salvo);
    }

    @Transactional
    public void excluir(Long id) {
        Orcamento orcamento = buscarEntidade(id);
        orcamentoRepository.delete(orcamento);
        log.info("Orçamento excluído: id={}", id);
    }

    @Transactional(readOnly = true)
    public ConsumoOrcamentoResponse consumo(Long id) {
        return calcularConsumo(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public ConsumoOrcamentoResponse consumoAtivoPorCategoria(Long categoriaId) {
        return calcularConsumo(buscarAtivoPorCategoria(categoriaId));
    }

    private ConsumoOrcamentoResponse calcularConsumo(Orcamento orcamento) {
        BigDecimal consumido = transacaoRepository.somarPorTipoCategoriaEPeriodo(
                TipoTransacao.DESPESA,
                orcamento.getCategoria().getId(),
                orcamento.getDataInicio(),
                orcamento.getDataFim());
        BigDecimal restante = orcamento.getValorLimite().subtract(consumido);
        return new ConsumoOrcamentoResponse(
                orcamento.getId(),
                orcamento.getNome(),
                orcamento.getCategoria().getNome(),
                orcamento.getValorLimite(),
                consumido,
                restante,
                restante.signum() < 0,
                orcamento.getDataInicio(),
                orcamento.getDataFim());
    }

    private Categoria validarRequest(OrcamentoRequest request, Long idIgnorado) {
        if (request.valorLimite() == null || request.valorLimite().signum() <= 0) {
            throw new BusinessException("O valor limite deve ser maior que zero.");
        }
        if (request.dataInicio().isAfter(request.dataFim())) {
            throw new BusinessException("A data inicial do orçamento não pode ser posterior à data final.");
        }
        Categoria categoria = categoriaService.buscarEntidade(request.categoriaId());
        if (categoria.getTipo() != TipoTransacao.DESPESA) {
            throw new BusinessException("Orçamentos só podem ser vinculados a categorias de despesa.");
        }

        boolean conflito = orcamentoRepository
                .findByCategoriaIdAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                        categoria.getId(), request.dataFim(), request.dataInicio())
                .stream()
                .anyMatch(existing -> idIgnorado == null || !existing.getId().equals(idIgnorado));
        if (conflito) {
            throw new InvalidOperationException("Já existe um orçamento para essa categoria em período sobreposto.");
        }
        return categoria;
    }
}
