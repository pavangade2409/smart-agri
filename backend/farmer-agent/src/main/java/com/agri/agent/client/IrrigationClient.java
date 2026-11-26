package com.agri.agent.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class IrrigationClient {
    private final RestClient client;
    private final ObjectMapper objectMapper;

    public IrrigationClient(RestClient.Builder builder,
                 @Value("${agri.services.irrigation-url}") String baseUrl,
                 ObjectMapper objectMapper) {
        client = builder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
    }

    public String getForFarm(Long farmId, String authorization) {
        List<Map<String, Object>> zones = client.get()
                .uri("/api/v1/irrigation/zones")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        if (zones == null) {
            return "No irrigation zone records were returned.";
        }

        List<Map<String, Object>> farmZones = zones.stream()
                .filter(zone -> farmId.equals(asLong(zone.get("farmId"))))
                .toList();
        try {
            return objectMapper.writeValueAsString(farmZones);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Could not serialize irrigation context",
                    exception
            );
        }
    }

    public String get(Long farmId) {
        try {
            String result = client.get()
                    .uri("/api/irrigation/farm/{farmId}/status", farmId)
                    .retrieve()
                    .body(String.class);
            return result == null ? "{}" : result;
        } catch (RuntimeException exception) {
            return "Service unavailable.";
        }
    }

    private Long asLong(Object value) {
        return value instanceof Number number ? number.longValue() : null;
    }
}
