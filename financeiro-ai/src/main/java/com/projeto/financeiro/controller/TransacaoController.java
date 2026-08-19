package com.projeto.financeiro.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import com.projeto.financeiro.dto.request.TransacaoRequest;
import com.projeto.financeiro.dto.response.TransacaoResponse;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.service.TransacaoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @PostMapping("/despesas")
    public ResponseEntity<TransacaoResponse> registrarDespesa(@Valid @RequestBody TransacaoRequest request) {
        TransacaoResponse response = transacaoService.registrarDespesa(request);
        return ResponseEntity.created(URI.create("/api/transacoes/" + response.id())).body(response);
    }

    @PostMapping("/receitas")
    public ResponseEntity<TransacaoResponse> registrarReceita(@Valid @RequestBody TransacaoRequest request) {
        TransacaoResponse response = transacaoService.registrarReceita(request);
        return ResponseEntity.created(URI.create("/api/transacoes/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public TransacaoResponse buscar(@PathVariable Long id) {
        return transacaoService.buscar(id);
    }

    @GetMapping
    public List<TransacaoResponse> consultar(
            @RequestParam(required = false) TipoTransacao tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long categoriaId) {
        return transacaoService.consultar(tipo, inicio, fim, categoriaId);
    }

    @GetMapping("/despesas")
    public List<TransacaoResponse> consultarDespesas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long categoriaId) {
        return transacaoService.consultar(TipoTransacao.DESPESA, inicio, fim, categoriaId);
    }

    @GetMapping("/receitas")
    public List<TransacaoResponse> consultarReceitas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(required = false) Long categoriaId) {
        return transacaoService.consultar(TipoTransacao.RECEITA, inicio, fim, categoriaId);
    }
}
