package com.agri.agent.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class WeatherClient {
    private final RestClient client;
    private final ObjectMapper objectMapper;

    public WeatherClient(RestClient.Builder builder,
                 @Value("${agri.services.weather-url}") String baseUrl,
                 ObjectMapper objectMapper) {
        client = builder.baseUrl(baseUrl).build();
        this.objectMapper = objectMapper;
    }

    public String get(FarmClient.FarmData farm, String authorization) {
        if (farm.latitude() == null || farm.longitude() == null) {
            return "Weather unavailable: farm coordinates are not set.";
        }
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("current", client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/weather/current")
                        .queryParam("latitude", farm.latitude())
                        .queryParam("longitude", farm.longitude())
                        .build())
                .header("Authorization", authorization)
                .retrieve()
                .body(Map.class));
        context.put("forecast", client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/weather/forecast")
                        .queryParam("latitude", farm.latitude())
                        .queryParam("longitude", farm.longitude())
                        .queryParam("days", 7)
                        .build())
                .header("Authorization", authorization)
                .retrieve()
                .body(Map.class));
        try {
            return objectMapper.writeValueAsString(context);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Could not serialize weather context",
                    exception
            );
        }
    }
}
