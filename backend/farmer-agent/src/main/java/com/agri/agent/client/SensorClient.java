package com.agri.agent.client;

import org.springframework.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SensorClient {
    private final RestClient client;

    public SensorClient(RestClient.Builder builder,
                 @Value("${agri.services.sensor-url}") String baseUrl) {
        client = builder.baseUrl(baseUrl).build();
    }

    public String get(Long farmId, String authorization) {
        String readings = client.get()
                .uri("/api/v1/sensors/farm/{farmId}/latest-readings", farmId)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(String.class);
        String npk = client.get()
                .uri("/api/v1/soil-health/farms/{farmId}/npk", farmId)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve()
                .body(String.class);
        return "Sensor readings: " + (readings == null ? "[]" : readings)
                + "\nNPK soil health measurements: " + (npk == null ? "[]" : npk);
    }
}
