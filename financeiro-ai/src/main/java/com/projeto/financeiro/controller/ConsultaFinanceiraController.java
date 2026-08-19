package com.projeto.financeiro.controller;

import java.time.LocalDate;

import com.projeto.financeiro.dto.response.GastoCategoriaResponse;
import com.projeto.financeiro.dto.response.MaioresDespesasResponse;
import com.projeto.financeiro.dto.response.SaldoFinanceiroResponse;
import com.projeto.financeiro.dto.response.TotalPeriodoResponse;
import com.projeto.financeiro.service.ConsultaFinanceiraService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/consultas")
public class ConsultaFinanceiraController {

    private final ConsultaFinanceiraService consultaFinanceiraService;

    public ConsultaFinanceiraController(ConsultaFinanceiraService consultaFinanceiraService) {
        this.consultaFinanceiraService = consultaFinanceiraService;
    }

    @GetMapping("/despesas/total")
    public TotalPeriodoResponse totalDespesas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return consultaFinanceiraService.totalDespesas(inicio, fim);
    }

    @GetMapping("/receitas/total")
    public TotalPeriodoResponse totalReceitas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return consultaFinanceiraService.totalReceitas(inicio, fim);
    }

    @GetMapping("/saldo")
    public SaldoFinanceiroResponse saldo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return consultaFinanceiraService.saldo(inicio, fim);
    }

    @GetMapping("/gastos/categoria/{categoriaId}")
    public GastoCategoriaResponse gastosCategoria(
            @PathVariable Long categoriaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return consultaFinanceiraService.gastosPorCategoria(categoriaId, inicio, fim);
    }

    @GetMapping("/despesas/maiores")
    public MaioresDespesasResponse maioresDespesas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
            @RequestParam(defaultValue = "5") int limite) {
        return consultaFinanceiraService.maioresDespesas(inicio, fim, limite);
    }
}
