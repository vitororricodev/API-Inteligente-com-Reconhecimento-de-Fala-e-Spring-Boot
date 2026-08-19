package com.projeto.financeiro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.projeto.financeiro.ai.client.AiAssistantService;
import com.projeto.financeiro.ai.speech.SpeechToTextService;
import com.projeto.financeiro.ai.speech.TextToSpeechService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class AssistantFacadeServiceTest {

    @Mock
    private SpeechToTextService speechToTextService;
    @Mock
    private AiAssistantService aiAssistantService;
    @Mock
    private TextToSpeechService textToSpeechService;

    @Test
    void deveExecutarPipelineCompletoDeVozNaOrdemEsperada() {
        MockMultipartFile audio = new MockMultipartFile("audio", "comando.mp3", "audio/mpeg", new byte[]{1, 2});
        when(speechToTextService.transcrever(audio)).thenReturn("Quanto gastei este mês?");
        when(aiAssistantService.responder("Quanto gastei este mês?")).thenReturn("Você gastou R$ 100,00 neste mês.");
        when(textToSpeechService.sintetizar("Você gastou R$ 100,00 neste mês.")).thenReturn(new byte[]{3, 4});

        AssistantFacadeService facade = new AssistantFacadeService(
                speechToTextService, aiAssistantService, textToSpeechService);

        var result = facade.processarVoz(audio);
        assertEquals("Quanto gastei este mês?", result.transcription());
        assertEquals("Você gastou R$ 100,00 neste mês.", result.response());
        assertEquals(2, result.audio().length);
    }
}
