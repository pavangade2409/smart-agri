package com.agri.agent.service;

import com.agri.agent.dto.AgentInsights;
import com.agri.agent.repository.ConversationRepository;
import com.agri.agent.repository.FarmEventRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AgentInsightsService {
    private static final long MINIMUM_FARMER_COHORT = 5;

    private final FarmEventRepository events;
    private final ConversationRepository conversations;

    public AgentInsightsService(
            FarmEventRepository events,
            ConversationRepository conversations
    ) {
        this.events = events;
        this.conversations = conversations;
    }

    public AgentInsights getAggregateInsights() {
        long farmerCount = events.countDistinctFarmersWithAgentEvents();
        if (farmerCount < MINIMUM_FARMER_COHORT) {
            return new AgentInsights(
                    false,
                    null,
                    null,
                    null,
                    null,
                    null,
                    Instant.now()
            );
        }

        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        return new AgentInsights(
                true,
                farmerCount,
                conversations.count(),
                events.countByEventType("FARMER_QUERY"),
                events.countByEventType("AGENT_RESPONSE"),
                events.countByEventTypeAndEventTimeAfter(
                        "FARMER_QUERY",
                        thirtyDaysAgo
                ),
                Instant.now()
        );
    }
}
