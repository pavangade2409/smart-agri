package com.agri.agent.controller;

import com.agri.agent.client.FarmClient;
import com.agri.agent.memory.FarmMemoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestControllerAdvice
public class AgentExceptionHandler {
    @ExceptionHandler({
            FarmClient.FarmNotFoundException.class,
            FarmMemoryService.ConversationAccessException.class
    })
    public ResponseEntity<Map<String, String>> notFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Farm or conversation not found"));
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> serviceUnavailable(
            RestClientException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", "A required farm service is unavailable"));
    }
}
