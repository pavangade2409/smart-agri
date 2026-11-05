package com.agri.agent.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class FarmClient {
    private final RestClient client;
    private final ObjectMapper objectMapper;

    public FarmClient(RestClient.Builder builder,
                 @Value("${agri.services.farm-url}") String baseUrl,
                 ObjectMapper objectMapper) {
        client = builder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
    }

    public FarmData get(Long id, Long farmerId, String authorization) {
        FarmData farm;
        try {
            farm = client.get()
                    .uri("/api/v1/farms/{farmId}", id)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(FarmData.class);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new FarmNotFoundException();
        }
        if (farm == null || !farmerId.equals(farm.farmerId())) {
            throw new FarmNotFoundException();
        }
        return farm;
    }

    public String asJson(FarmData farm) {
        try {
            return objectMapper.writeValueAsString(farm);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not serialize farm context", exception);
        }
    }

    public record FarmData(
            Long farmId,
            Long farmerId,
            String farmName,
            Double latitude,
            Double longitude,
            Double totalAcres) {
    }

    public static class FarmNotFoundException extends RuntimeException {
        public FarmNotFoundException() {
            super("Farm not found");
        }
    }
}
