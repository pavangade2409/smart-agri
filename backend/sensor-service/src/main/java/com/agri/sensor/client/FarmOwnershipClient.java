package com.agri.sensor.client;

import com.agri.sensor.exception.ResourceNotFoundException;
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
            @Value("${services.farm.base-url:http://localhost:8082}") String baseUrl) {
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
                throw new ResourceNotFoundException("Sensor or farm not found");
            }
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException("Sensor or farm not found");
        }
    }

    public void requirePlotOnFarm(Long plotId, Long farmId, String authorization) {
        try {
            PlotResponse plot = client.get()
                    .uri("/api/plots/{plotId}", plotId)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(PlotResponse.class);
            if (plot == null || !farmId.equals(plot.farmId())) {
                throw new ResourceNotFoundException("Field not found for farm");
            }
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException("Field not found for farm");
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

    public record FarmResponse(Long farmId, Long farmerId) {
    }

    private record PlotResponse(Long plotId, Long farmId) {
    }

}
