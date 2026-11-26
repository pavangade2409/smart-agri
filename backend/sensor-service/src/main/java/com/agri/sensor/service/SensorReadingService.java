package com.agri.sensor.service;

import java.util.UUID;

import com.agri.sensor.dto.request.SensorReadingRequest;
import com.agri.sensor.dto.response.SensorReadingResponse;

public interface SensorReadingService {

    SensorReadingResponse record(
            SensorReadingRequest request,
            Long farmerId,
            String role,
            String authorization
    );

    SensorReadingResponse getLatest(
            UUID sensorId,
            Long farmerId,
            String role,
            String authorization
    );
}