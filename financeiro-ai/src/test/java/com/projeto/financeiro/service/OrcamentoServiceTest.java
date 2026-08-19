package com.projeto.financeiro.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import com.projeto.financeiro.dto.request.OrcamentoRequest;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.Orcamento;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.InvalidOperationException;
import com.projeto.financeiro.mapper.CategoriaMapper;
import com.projeto.financeiro.mapper.OrcamentoMapper;
import com.projeto.financeiro.repository.OrcamentoRepository;
import com.projeto.financeiro.repository.TransacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrcamentoServiceTest {

    @Mock
    private OrcamentoRepository orcamentoRepository;
    @Mock
    private TransacaoRepository transacaoRepository;
    @Mock
    private CategoriaService categoriaService;

    private OrcamentoService service;

    @BeforeEach
    void setup() {
        Clock clock = Clock.fixed(Instant.parse("2026-08-19T12:00:00Z"), ZoneId.of("America/Bahia"));
        service = new OrcamentoService(
                orcamentoRepository,
                transacaoRepository,
                categoriaService,
                new OrcamentoMapper(new CategoriaMapper()),
                clock);
    }

    @Test
    void naoDevePermitirOrcamentosSobrepostosNaMesmaCategoria() {
        Categoria categoria = new Categoria("Alimentação", TipoTransacao.DESPESA);
        when(categoriaService.buscarEntidade(1L)).thenReturn(categoria);
        when(orcamentoRepository.findByCategoriaIdAndDataInicioLessThanEqualAndDataFimGreaterThanEqual(
                any(), any(), any()))
                .thenReturn(List.of(new Orcamento(
                        "Agosto",
                        new BigDecimal("1000.00"),
                        LocalDate.of(2026, 8, 1),
                        LocalDate.of(2026, 8, 31),
                        categoria)));

        OrcamentoRequest request = new OrcamentoRequest(
                "Segunda quinzena",
                new BigDecimal("500.00"),
                LocalDate.of(2026, 8, 15),
                LocalDate.of(2026, 8, 31),
                1L);

        assertThrows(InvalidOperationException.class, () -> service.criar(request));
    }
}
