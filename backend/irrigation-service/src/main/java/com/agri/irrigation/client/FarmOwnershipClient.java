package com.agri.irrigation.client;

import com.agri.irrigation.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class FarmOwnershipClient {
    private final RestClient client;

    public FarmOwnershipClient(
            RestClient.Builder builder,
            @Value("${services.farm.base-url}") String baseUrl) {
        client = builder.baseUrl(baseUrl).build();
    }

    public void requireOwnedFarm(Long farmId, Long farmerId, String authorization) {
        try {
            FarmResponse farm = client.get()
                    .uri("/api/v1/farms/{farmId}", farmId)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(FarmResponse.class);
            if (farm == null || !farmerId.equals(farm.farmerId())) {
                throw new ResourceNotFoundException("Irrigation zone not found");
            }
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException("Irrigation zone not found");
        }
    }

    public List<Long> getOwnedFarmIds(String authorization) {
        List<FarmResponse> farms = client.get()
                .uri("/api/v1/farms/mine")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return farms == null ? List.of()
                : farms.stream().map(FarmResponse::farmId).toList();
    }

    private record FarmResponse(Long farmId, Long farmerId) {
    }
}
