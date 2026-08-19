package com.projeto.financeiro.service;

import java.util.List;

import com.projeto.financeiro.dto.request.CategoriaRequest;
import com.projeto.financeiro.dto.response.CategoriaResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.exception.InvalidOperationException;
import com.projeto.financeiro.exception.ResourceNotFoundException;
import com.projeto.financeiro.mapper.CategoriaMapper;
import com.projeto.financeiro.repository.CategoriaRepository;
import com.projeto.financeiro.repository.OrcamentoRepository;
import com.projeto.financeiro.repository.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {

    private static final Logger log = LoggerFactory.getLogger(CategoriaService.class);

    private final CategoriaRepository categoriaRepository;
    private final TransacaoRepository transacaoRepository;
    private final OrcamentoRepository orcamentoRepository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            TransacaoRepository transacaoRepository,
            OrcamentoRepository orcamentoRepository,
            CategoriaMapper categoriaMapper) {
        this.categoriaRepository = categoriaRepository;
        this.transacaoRepository = transacaoRepository;
        this.orcamentoRepository = orcamentoRepository;
        this.categoriaMapper = categoriaMapper;
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest request) {
        String nome = normalizarNome(request.nome());
        if (categoriaRepository.existsByNomeIgnoreCaseAndTipo(nome, request.tipo())) {
            throw new BusinessException("Já existe uma categoria com esse nome e tipo.");
        }
        Categoria categoria = categoriaRepository.save(new Categoria(nome, request.tipo()));
        log.info("Categoria criada: id={}, tipo={}", categoria.getId(), categoria.getTipo());
        return categoriaMapper.toResponse(categoria);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(categoriaMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscar(Long id) {
        return categoriaMapper.toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Categoria buscarEntidade(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada."));
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorNomeETipo(String nome, TipoTransacao tipo) {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("O nome da categoria é obrigatório.");
        }
        return categoriaRepository.findByNomeIgnoreCaseAndTipo(nome.trim(), tipo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Não existe categoria cadastrada com o nome informado para o tipo " + tipo + "."));
    }

    @Transactional
    public CategoriaResponse alterar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarEntidade(id);
        String nome = normalizarNome(request.nome());

        categoriaRepository.findByNomeIgnoreCaseAndTipo(nome, request.tipo())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException("Já existe uma categoria com esse nome e tipo.");
                });

        if (categoria.getTipo() != request.tipo()
                && (transacaoRepository.existsByCategoriaId(id) || orcamentoRepository.existsByCategoriaId(id))) {
            throw new InvalidOperationException("Não é possível alterar o tipo de uma categoria que já possui movimentações ou orçamentos.");
        }

        categoria.setNome(nome);
        categoria.setTipo(request.tipo());
        Categoria salva = categoriaRepository.save(categoria);
        log.info("Categoria alterada: id={}", id);
        return categoriaMapper.toResponse(salva);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarEntidade(id);
        if (transacaoRepository.existsByCategoriaId(id) || orcamentoRepository.existsByCategoriaId(id)) {
            throw new InvalidOperationException("Não é possível excluir uma categoria que possui transações ou orçamentos vinculados.");
        }
        categoriaRepository.delete(categoria);
        log.info("Categoria excluída: id={}", id);
    }

    private String normalizarNome(String nome) {
        return nome.trim().replaceAll("\\s+", " ");
    }
}
