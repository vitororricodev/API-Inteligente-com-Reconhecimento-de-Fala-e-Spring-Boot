package com.projeto.financeiro.controller;

import java.util.Base64;

import com.projeto.financeiro.ai.model.VoiceProcessingResult;
import com.projeto.financeiro.dto.request.AssistantMessageRequest;
import com.projeto.financeiro.dto.response.AssistantMessageResponse;
import com.projeto.financeiro.dto.response.VoiceAssistantResponse;
import com.projeto.financeiro.service.AssistantFacadeService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final AssistantFacadeService assistantFacadeService;

    public AssistantController(AssistantFacadeService assistantFacadeService) {
        this.assistantFacadeService = assistantFacadeService;
    }

    @PostMapping("/message")
    public AssistantMessageResponse message(@Valid @RequestBody AssistantMessageRequest request) {
        return new AssistantMessageResponse(assistantFacadeService.processarMensagem(request.message()));
    }

    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VoiceAssistantResponse voice(@RequestPart("audio") MultipartFile audio) {
        VoiceProcessingResult result = assistantFacadeService.processarVoz(audio);
        return new VoiceAssistantResponse(
                result.transcription(),
                result.response(),
                "audio/mpeg",
                Base64.getEncoder().encodeToString(result.audio()));
    }

    @PostMapping(value = "/voice/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    public ResponseEntity<byte[]> voiceAudio(@RequestPart("audio") MultipartFile audio) {
        VoiceProcessingResult result = assistantFacadeService.processarVoz(audio);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(result.audio());
    }
}
