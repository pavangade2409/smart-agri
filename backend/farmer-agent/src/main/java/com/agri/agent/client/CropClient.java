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
import java.util.HashMap;
import java.util.UUID;

@Component
public class CropClient {
    private final RestClient client;
    private final ObjectMapper objectMapper;

    public CropClient(RestClient.Builder builder,
                 @Value("${agri.services.crop-url}") String baseUrl,
                 ObjectMapper objectMapper) {
        client = builder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
    }

    public String getForFarm(Long farmId, String authorization) {
        List<Map<String, Object>> plantings = client.get()
                .uri("/api/v1/crops/plantings")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        if (plantings == null) {
            return "No crop planting records were returned.";
        }
        List<Map<String, Object>> farmPlantings = plantings.stream()
                .filter(planting -> farmId.equals(asLong(planting.get("farmId"))))
                .map(planting -> includeCropRequirements(planting, authorization))
                .toList();
        try {
            return objectMapper.writeValueAsString(farmPlantings);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Could not serialize crop context",
                    exception
            );
        }
    }

    private Map<String, Object> includeCropRequirements(
            Map<String, Object> planting,
            String authorization) {
        Map<String, Object> enriched = new HashMap<>(planting);
        Object rawCropId = planting.get("cropId");
        if (rawCropId == null) {
            return enriched;
        }
        Map<String, Object> crop = client.get()
                .uri("/api/v1/crops/{cropId}", UUID.fromString(rawCropId.toString()))
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        if (crop != null) {
            Map<String, Object> requirements = new HashMap<>();
            requirements.put("minPh", crop.get("minPh"));
            requirements.put("maxPh", crop.get("maxPh"));
            requirements.put("nutrientTargetsAvailable", false);
            requirements.put("ecTargetsAvailable", false);
            enriched.put("cropRequirements", requirements);
        }
        return enriched;
    }

    private Long asLong(Object value) {
        return value instanceof Number number ? number.longValue() : null;
    }
}
