package com.projeto.financeiro.config;

import com.projeto.financeiro.ai.prompt.SystemPrompt;
import com.projeto.financeiro.ai.tools.CategoriaTools;
import com.projeto.financeiro.ai.tools.ConsultaFinanceiraTools;
import com.projeto.financeiro.ai.tools.OrcamentoTools;
import com.projeto.financeiro.ai.tools.TransacaoTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    ChatClient chatClient(
            ChatClient.Builder builder,
            CategoriaTools categoriaTools,
            TransacaoTools transacaoTools,
            OrcamentoTools orcamentoTools,
            ConsultaFinanceiraTools consultaFinanceiraTools) {

        return builder
                .defaultSystem(SystemPrompt.TEXT)
                .defaultTools(categoriaTools, transacaoTools, orcamentoTools, consultaFinanceiraTools)
                .build();
    }
}
