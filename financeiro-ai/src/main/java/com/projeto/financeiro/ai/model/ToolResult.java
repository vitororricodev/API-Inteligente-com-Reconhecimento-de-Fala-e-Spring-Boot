package com.projeto.financeiro.ai.model;

import java.util.List;

public record ToolResult<T>(
        boolean sucesso,
        String codigo,
        String mensagem,
        T dados,
        List<String> dadosAusentes) {

    public static <T> ToolResult<T> sucesso(T dados) {
        return sucesso("Operação concluída com dados reais da aplicação.", dados);
    }

    public static <T> ToolResult<T> sucesso(String mensagem, T dados) {
        return new ToolResult<>(true, "OK", mensagem, dados, List.of());
    }

    public static <T> ToolResult<T> dadosAusentes(String mensagem, String... campos) {
        return new ToolResult<>(false, "DADOS_AUSENTES", mensagem, null, List.of(campos));
    }

    public static <T> ToolResult<T> falha(String codigo, String mensagem) {
        return new ToolResult<>(false, codigo, mensagem, null, List.of());
    }
}
