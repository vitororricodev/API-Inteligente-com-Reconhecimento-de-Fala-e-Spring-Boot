package com.projeto.financeiro.ai.speech;

import com.projeto.financeiro.exception.AiIntegrationException;
import com.projeto.financeiro.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.stereotype.Service;

@Service
public class TextToSpeechService {

    private static final Logger log = LoggerFactory.getLogger(TextToSpeechService.class);
    private final TextToSpeechModel textToSpeechModel;

    public TextToSpeechService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    public byte[] sintetizar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new BusinessException("O texto para síntese de voz não pode estar vazio.");
        }
        log.info("Gerando áudio da resposta; caracteres={}", texto.length());
        try {
            TextToSpeechResponse response = textToSpeechModel.call(new TextToSpeechPrompt(texto));
            byte[] audio = response.getResult().getOutput();
            if (audio == null || audio.length == 0) {
                throw new AiIntegrationException("O serviço de voz não retornou áudio válido.", null);
            }
            return audio;
        } catch (AiIntegrationException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new AiIntegrationException("Não foi possível gerar a resposta em áudio.", ex);
        }
    }
}
