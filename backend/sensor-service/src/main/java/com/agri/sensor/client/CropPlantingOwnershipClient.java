package com.agri.sensor.client;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.agri.sensor.exception.ResourceNotFoundException;

@Component
public class CropPlantingOwnershipClient {
    private final RestClient client;

    public CropPlantingOwnershipClient(
            RestClient.Builder builder,
            @Value("${services.crop.base-url}") String baseUrl) {
        client = builder.baseUrl(baseUrl).build();
    }

    public void requirePlantingOnFarm(UUID plantingId, Long farmId, String authorization) {
        List<CropPlantingResponse> plantings = client.get()
                .uri("/api/v1/crops/plantings")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        boolean matches = plantings != null && plantings.stream()
                .anyMatch(planting -> plantingId.equals(planting.id())
                        && farmId.equals(planting.farmId())
                        && !planting.archived());
        if (!matches) {
            throw new ResourceNotFoundException("Crop planting not found for farm");
        }
    }

    private record CropPlantingResponse(UUID id, Long farmId, boolean archived) {
    }
}
