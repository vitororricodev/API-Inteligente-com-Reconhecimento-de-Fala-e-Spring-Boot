package com.projeto.financeiro.ai.model;

public record VoiceProcessingResult(String transcription, String response, byte[] audio) {
}
