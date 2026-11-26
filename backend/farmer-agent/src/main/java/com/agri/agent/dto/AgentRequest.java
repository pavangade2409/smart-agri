package com.agri.agent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AgentRequest(
        Long farmId,

        @Size(max = 64, message = "conversationId must not exceed 64 characters")
        String conversationId,

        @NotBlank(message = "message is required")
        @Size(max = 2000, message = "message must not exceed 2000 characters")
        String message,

        @Size(max = 10, message = "language must not exceed 10 characters")
        String language
) {
}