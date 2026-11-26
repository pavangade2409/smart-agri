package com.agri.agent.dto;

import java.time.Instant;

public record AgentInsights(
        boolean available,
        Long farmersRepresented,
        Long conversations,
        Long questions,
        Long answers,
        Long questionsLast30Days,
        Instant generatedAt
) {
}
