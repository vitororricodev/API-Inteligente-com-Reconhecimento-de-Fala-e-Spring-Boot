package com.projeto.financeiro.ai.client;

import com.projeto.financeiro.exception.AiIntegrationException;
import com.projeto.financeiro.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantService.class);
    private final ChatClient chatClient;

    public AiAssistantService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String responder(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            throw new BusinessException("A mensagem não pode estar vazia.");
        }
        log.info("Processando mensagem no assistente; tamanho={}", mensagem.length());
        try {
            String resposta = chatClient.prompt().user(mensagem).call().content();
            if (resposta == null || resposta.isBlank()) {
                throw new AiIntegrationException("O serviço de IA não retornou uma resposta válida.", null);
            }
            return resposta;
        } catch (AiIntegrationException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new AiIntegrationException("Não foi possível processar a solicitação no serviço de IA.", ex);
        }
    }
}
