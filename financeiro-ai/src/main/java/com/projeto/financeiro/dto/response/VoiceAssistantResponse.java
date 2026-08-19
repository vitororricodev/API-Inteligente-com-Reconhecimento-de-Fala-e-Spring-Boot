package com.projeto.financeiro.dto.response;

public record VoiceAssistantResponse(
        String transcription,
        String response,
        String audioContentType,
        String audioBase64) {
}
