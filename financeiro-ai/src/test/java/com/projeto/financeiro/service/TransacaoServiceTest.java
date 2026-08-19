package com.projeto.financeiro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import com.projeto.financeiro.dto.request.TransacaoRequest;
import com.projeto.financeiro.dto.response.TransacaoResponse;
import com.projeto.financeiro.entity.Categoria;
import com.projeto.financeiro.entity.enums.TipoTransacao;
import com.projeto.financeiro.exception.BusinessException;
import com.projeto.financeiro.mapper.CategoriaMapper;
import com.projeto.financeiro.mapper.TransacaoMapper;
import com.projeto.financeiro.repository.TransacaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;
    @Mock
    private CategoriaService categoriaService;

    private TransacaoService service;

    @BeforeEach
    void setup() {
        Clock clock = Clock.fixed(Instant.parse("2026-08-19T12:00:00Z"), ZoneId.of("America/Bahia"));
        service = new TransacaoService(
                transacaoRepository,
                categoriaService,
                new TransacaoMapper(new CategoriaMapper()),
                clock);
        when(transacaoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void deveRegistrarDespesaComDataDaAplicacaoQuandoDataNaoFoiInformada() {
        when(categoriaService.buscarEntidade(1L)).thenReturn(new Categoria("Alimentação", TipoTransacao.DESPESA));

        TransacaoResponse response = service.registrarDespesa(
                new TransacaoRequest("Almoço", new BigDecimal("35.00"), null, 1L));

        assertEquals(TipoTransacao.DESPESA, response.tipo());
        assertEquals("2026-08-19", response.data().toString());
        assertEquals(new BigDecimal("35.00"), response.valor());
    }

    @Test
    void naoDeveRegistrarDespesaEmCategoriaDeReceita() {
        when(categoriaService.buscarEntidade(1L)).thenReturn(new Categoria("Salário", TipoTransacao.RECEITA));

        assertThrows(BusinessException.class, () -> service.registrarDespesa(
                new TransacaoRequest("Almoço", new BigDecimal("35.00"), null, 1L)));
    }
}
