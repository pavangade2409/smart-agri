package com.agri.agent.service;

import com.agri.agent.repository.ConversationRepository;
import com.agri.agent.repository.FarmEventRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AgentInsightsServiceTest {
    private final FarmEventRepository events = mock(FarmEventRepository.class);
    private final ConversationRepository conversations = mock(ConversationRepository.class);
    private final AgentInsightsService service = new AgentInsightsService(events, conversations);

    @Test
    void returnsAggregateCountsWithoutReturningIndividualRecords() {
        when(events.countDistinctFarmersWithAgentEvents()).thenReturn(18L);
        when(conversations.count()).thenReturn(31L);
        when(events.countByEventType("FARMER_QUERY")).thenReturn(96L);
        when(events.countByEventType("AGENT_RESPONSE")).thenReturn(91L);
        when(events.countByEventTypeAndEventTimeAfter(
                org.mockito.ArgumentMatchers.eq("FARMER_QUERY"),
                any(Instant.class)
        )).thenReturn(12L);

        var insights = service.getAggregateInsights();

        assertTrue(insights.available());
        assertEquals(18L, insights.farmersRepresented());
        assertEquals(31L, insights.conversations());
        assertEquals(96L, insights.questions());
        assertEquals(91L, insights.answers());
        assertEquals(12L, insights.questionsLast30Days());
        assertNotNull(insights.generatedAt());
        verify(events).countDistinctFarmersWithAgentEvents();
    }

    @Test
    void suppressesInsightsForSmallCohorts() {
        when(events.countDistinctFarmersWithAgentEvents()).thenReturn(4L);

        var insights = service.getAggregateInsights();

        assertFalse(insights.available());
        assertNull(insights.questions());
        assertNull(insights.farmersRepresented());
    }
}
