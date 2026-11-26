package com.agri.agent.dto;

import java.util.List;

public record AgentResponse(

        String conversationId,

        String answer,

        String recommendation,

        String source,

        boolean webResearchAvailable,

        List<WebSource> webSources
) {
}