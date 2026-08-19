package com.projeto.financeiro.service;

import com.projeto.financeiro.ai.client.AiAssistantService;
import com.projeto.financeiro.ai.model.VoiceProcessingResult;
import com.projeto.financeiro.ai.speech.SpeechToTextService;
import com.projeto.financeiro.ai.speech.TextToSpeechService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AssistantFacadeService {

    private final SpeechToTextService speechToTextService;
    private final AiAssistantService aiAssistantService;
    private final TextToSpeechService textToSpeechService;

    public AssistantFacadeService(
            SpeechToTextService speechToTextService,
            AiAssistantService aiAssistantService,
            TextToSpeechService textToSpeechService) {
        this.speechToTextService = speechToTextService;
        this.aiAssistantService = aiAssistantService;
        this.textToSpeechService = textToSpeechService;
    }

    public String processarMensagem(String mensagem) {
        return aiAssistantService.responder(mensagem);
    }

    public VoiceProcessingResult processarVoz(MultipartFile audio) {
        String transcription = speechToTextService.transcrever(audio);
        String response = aiAssistantService.responder(transcription);
        byte[] responseAudio = textToSpeechService.sintetizar(response);
        return new VoiceProcessingResult(transcription, response, responseAudio);
    }
}
