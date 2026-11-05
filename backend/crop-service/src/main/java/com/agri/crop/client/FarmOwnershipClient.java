package com.agri.crop.client;

import com.agri.crop.exception.CropNotFoundException;
import com.agri.crop.exception.FarmServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.net.http.HttpClient;
import org.springframework.http.client.JdkClientHttpRequestFactory;

@Component
public class FarmOwnershipClient {

    private final RestClient restClient;

    public FarmOwnershipClient(
            RestClient.Builder builder,
            @Value("${services.farm.base-url:http://localhost:8082}") String farmServiceUrl) {
        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(
                        HttpClient.newBuilder()
                                .connectTimeout(Duration.ofSeconds(2))
                                .build()
                );
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = builder
                .baseUrl(farmServiceUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public void requireOwnedFarm(Long farmId, Long farmerId, String authorization) {
        try {
            FarmResponse farm = restClient.get()
                    .uri("/api/v1/farms/{farmId}", farmId)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(FarmResponse.class);

            if (farm == null || !farmerId.equals(farm.farmerId())) {
                throw new CropNotFoundException("Farm not found");
            }
        } catch (HttpClientErrorException.NotFound exception) {
            throw new CropNotFoundException("Farm not found");
        } catch (RestClientException exception) {
            throw new FarmServiceUnavailableException(
                    "Farm ownership could not be verified",
                    exception
            );
        }
    }

    private record FarmResponse(Long farmId, Long farmerId) {
    }
}
