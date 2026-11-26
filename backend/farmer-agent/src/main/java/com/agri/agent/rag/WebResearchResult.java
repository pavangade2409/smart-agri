package com.agri.agent.rag;

import com.agri.agent.dto.WebSource;

import java.util.List;

public record WebResearchResult(
        boolean available,
        boolean officialSourceFound,
        String context,
        List<WebSource> sources
) {
    public static WebResearchResult unavailable() {
        return new WebResearchResult(
                false,
                false,
                "Live web research is unavailable. Do not claim that current online sources were checked.",
                List.of()
        );
    }
}
