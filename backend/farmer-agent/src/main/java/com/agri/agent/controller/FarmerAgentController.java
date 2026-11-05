package com.agri.agent.controller;

import com.agri.agent.agent.AgentOrchestrator;
import com.agri.agent.dto.AgentRequest;
import com.agri.agent.dto.AgentResponse;
import com.agri.agent.security.AgentPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/farmer-agent")
public class FarmerAgentController {

    private final AgentOrchestrator orchestrator;

    public FarmerAgentController(AgentOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping(
            value = "/ask",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<AgentResponse> ask(
            @Valid @RequestBody AgentRequest request,
            @AuthenticationPrincipal AgentPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.ok(
                orchestrator.process(request, principal.userId(), authorization)
        );
    }

    @GetMapping("/health")
    public String health() {
        return "Farmer Agent is running";
    }
}