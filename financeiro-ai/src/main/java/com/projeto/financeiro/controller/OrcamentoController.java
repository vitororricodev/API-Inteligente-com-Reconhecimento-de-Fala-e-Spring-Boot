package com.projeto.financeiro.controller;

import java.net.URI;
import java.util.List;

import com.projeto.financeiro.dto.request.OrcamentoRequest;
import com.projeto.financeiro.dto.response.ConsumoOrcamentoResponse;
import com.projeto.financeiro.dto.response.OrcamentoResponse;
import com.projeto.financeiro.service.OrcamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoController {

    private final OrcamentoService orcamentoService;

    public OrcamentoController(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }

    @PostMapping
    public ResponseEntity<OrcamentoResponse> criar(@Valid @RequestBody OrcamentoRequest request) {
        OrcamentoResponse response = orcamentoService.criar(request);
        return ResponseEntity.created(URI.create("/api/orcamentos/" + response.id())).body(response);
    }

    @GetMapping
    public List<OrcamentoResponse> listar() {
        return orcamentoService.listar();
    }

    @GetMapping("/{id}")
    public OrcamentoResponse buscar(@PathVariable Long id) {
        return orcamentoService.buscar(id);
    }

    @PutMapping("/{id}")
    public OrcamentoResponse alterar(@PathVariable Long id, @Valid @RequestBody OrcamentoRequest request) {
        return orcamentoService.alterar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        orcamentoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/consumo")
    public ConsumoOrcamentoResponse consumo(@PathVariable Long id) {
        return orcamentoService.consumo(id);
    }
}
