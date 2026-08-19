package com.projeto.financeiro.ai.speech;

import java.util.Locale;
import java.util.Set;

import com.projeto.financeiro.exception.AiIntegrationException;
import com.projeto.financeiro.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SpeechToTextService {

    private static final Logger log = LoggerFactory.getLogger(SpeechToTextService.class);
    private static final long MAX_AUDIO_BYTES = 25L * 1024 * 1024;
    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of(
            "mp3", "mp4", "mpeg", "mpga", "m4a", "wav", "webm");

    private final TranscriptionModel transcriptionModel;

    public SpeechToTextService(TranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    public String transcrever(MultipartFile audio) {
        validar(audio);
        log.info("Transcrevendo áudio; bytes={}", audio.getSize());
        try {
            String texto = transcriptionModel.transcribe(audio.getResource());
            if (texto == null || texto.isBlank()) {
                throw new AiIntegrationException("O áudio não produziu uma transcrição válida.", null);
            }
            return texto.trim();
        } catch (AiIntegrationException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new AiIntegrationException("Não foi possível transcrever o áudio.", ex);
        }
    }

    private void validar(MultipartFile audio) {
        if (audio == null || audio.isEmpty()) {
            throw new BusinessException("O arquivo de áudio é obrigatório.");
        }
        if (audio.getSize() > MAX_AUDIO_BYTES) {
            throw new BusinessException("O arquivo de áudio excede 25 MB.");
        }
        String nome = audio.getOriginalFilename();
        if (nome == null || !nome.contains(".")) {
            throw new BusinessException("O arquivo de áudio precisa possuir uma extensão válida.");
        }
        String extensao = nome.substring(nome.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new BusinessException("Formato de áudio não suportado. Use mp3, mp4, mpeg, mpga, m4a, wav ou webm.");
        }
    }
}
