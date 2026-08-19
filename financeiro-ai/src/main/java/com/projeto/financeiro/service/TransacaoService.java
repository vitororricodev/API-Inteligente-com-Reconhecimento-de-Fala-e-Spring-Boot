package com.projeto.financeiro.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import com.projeto.financeiro.dto.request.TransacaoRequest;
import com.projeto.financeiro.dto.response.TransacaoResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.Transacao;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.exception.ResourceNotFoundException;
import com.projeto.financeiro.mapper.TransacaoMapper;
import com.projeto.financeiro.repository.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransacaoService {

    private static final Logger log = LoggerFactory.getLogger(TransacaoService.class);

    private final TransacaoRepository transacaoRepository;
    private final CategoriaService categoriaService;
    private final TransacaoMapper transacaoMapper;
    private final Clock clock;

    public TransacaoService(
            TransacaoRepository transacaoRepository,
            CategoriaService categoriaService,
            TransacaoMapper transacaoMapper,
            Clock clock) {
        this.transacaoRepository = transacaoRepository;
        this.categoriaService = categoriaService;
        this.transacaoMapper = transacaoMapper;
        this.clock = clock;
    }

    @Transactional
    public TransacaoResponse registrarDespesa(TransacaoRequest request) {
        return registrar(request.descricao(), request.valor(), request.data(), request.categoriaId(), TipoTransacao.DESPESA);
    }

    @Transactional
    public TransacaoResponse registrarReceita(TransacaoRequest request) {
        return registrar(request.descricao(), request.valor(), request.data(), request.categoriaId(), TipoTransacao.RECEITA);
    }

    @Transactional
    public TransacaoResponse registrarDespesa(String descricao, BigDecimal valor, Long categoriaId) {
        return registrar(descricao, valor, null, categoriaId, TipoTransacao.DESPESA);
    }

    @Transactional
    public TransacaoResponse registrarReceita(String descricao, BigDecimal valor, Long categoriaId) {
        return registrar(descricao, valor, null, categoriaId, TipoTransacao.RECEITA);
    }

    private TransacaoResponse registrar(
            String descricao,
            BigDecimal valor,
            LocalDate data,
            Long categoriaId,
            TipoTransacao tipo) {

        validarDescricaoEValor(descricao, valor);
        Categoria categoria = categoriaService.buscarEntidade(categoriaId);
        if (categoria.getTipo() != tipo) {
            throw new BusinessException("A categoria informada não aceita transações do tipo " + tipo + ".");
        }

        LocalDate dataEfetiva = data != null ? data : LocalDate.now(clock);
        Transacao transacao = new Transacao(descricao.trim(), valor, dataEfetiva, tipo, categoria);
        Transacao salva = transacaoRepository.save(transacao);
        log.info("Transação persistida: id={}, tipo={}, valor={}", salva.getId(), tipo, valor);
        return transacaoMapper.toResponse(salva);
    }

    @Transactional(readOnly = true)
    public TransacaoResponse buscar(Long id) {
        return transacaoMapper.toResponse(transacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada.")));
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> consultar(TipoTransacao tipo, LocalDate inicio, LocalDate fim, Long categoriaId) {
        validarPeriodo(inicio, fim);
        if (categoriaId != null) {
            categoriaService.buscarEntidade(categoriaId);
        }
        return transacaoRepository.buscar(tipo, inicio, fim, categoriaId)
                .stream()
                .map(transacaoMapper::toResponse)
                .toList();
    }

    private void validarDescricaoEValor(String descricao, BigDecimal valor) {
        if (descricao == null || descricao.isBlank()) {
            throw new BusinessException("A descrição da transação é obrigatória.");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new BusinessException("O valor da transação deve ser maior que zero.");
        }
    }

    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            throw new BusinessException("A data inicial não pode ser posterior à data final.");
        }
    }
}
