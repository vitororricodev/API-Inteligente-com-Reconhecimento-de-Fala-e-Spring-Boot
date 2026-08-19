package com.projeto.financeiro.ai.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;

import com.projeto.financeiro.ai.model.ToolResult;
import com.projeto.financeiro.dto.response.TransacaoResponse;
import com.projeto.financeiro.service.CategoriaService;
import com.projeto.financeiro.service.TransacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransacaoToolsTest {

    @Mock
    private TransacaoService transacaoService;
    @Mock
    private CategoriaService categoriaService;

    @Test
    void deveRecusarRegistroSemCategoriaEmVezDeInventarUma() {
        TransacaoTools tools = new TransacaoTools(transacaoService, categoriaService);

        ToolResult<TransacaoResponse> result = tools.registrarDespesa(
                "Almoço", new BigDecimal("35.00"), null);

        assertFalse(result.sucesso());
        assertEquals("DADOS_AUSENTES", result.codigo());
        assertEquals("categoria", result.dadosAusentes().getFirst());
        verifyNoInteractions(transacaoService, categoriaService);
    }
}
