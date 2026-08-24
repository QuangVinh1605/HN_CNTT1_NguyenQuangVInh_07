package org.example.hackathon_de07.model.dto.request;

public record ChatRequest(
        String sessionId,
        String message
) {
}
