package com.agri.sensor.service;

import java.util.UUID;
import java.util.List;

import com.agri.sensor.dto.request.CreateSensorRequest;
import com.agri.sensor.dto.response.SensorResponse;
import com.agri.sensor.dto.response.SensorObservationResponse;

public interface SensorService {

    SensorResponse create(
            CreateSensorRequest request,
            Long farmerId,
            String role,
            String authorization
    );

    SensorResponse getById(
            UUID id,
            Long farmerId,
            String role,
            String authorization
    );
    SensorResponse getSensorByFarmAndZone(
            Long farmId,
            UUID zoneId,
            Long farmerId,
            String role,
            String authorization
    );

    List<SensorResponse> getAll(
            Long farmerId,
            String role,
            String authorization
    );

    List<SensorObservationResponse> getLatestReadingsForFarm(
            Long farmId,
            Long farmerId,
            String role,
            String authorization
    );
}
