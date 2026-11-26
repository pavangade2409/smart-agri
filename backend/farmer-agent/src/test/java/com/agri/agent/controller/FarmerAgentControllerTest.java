package com.agri.agent.controller;

import com.agri.agent.agent.AgentOrchestrator;
import com.agri.agent.security.AgentPrincipal;
import com.agri.agent.service.AgentInsightsService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class FarmerAgentControllerTest {
    private final AgentOrchestrator orchestrator = mock(AgentOrchestrator.class);
    private final AgentInsightsService insights = mock(AgentInsightsService.class);
    private final FarmerAgentController controller =
            new FarmerAgentController(orchestrator, insights);

    @Test
    void deniesAggregateInsightsToFarmerAccounts() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.adminInsights(new AgentPrincipal(42L, "FARMER"))
        );

        assertEquals(403, error.getStatusCode().value());
        verifyNoInteractions(insights);
    }
}
