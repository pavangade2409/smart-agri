package com.agri.sensor.service;

import java.util.List;
import java.time.LocalDate;
import java.util.UUID;

import com.agri.sensor.dto.request.CreateNpkMeasurementRequest;
import com.agri.sensor.dto.response.NpkMeasurementResponse;
import com.agri.sensor.enums.SoilTestingSeason;

public interface NpkMeasurementService {
    NpkMeasurementResponse create(
            CreateNpkMeasurementRequest request,
            Long farmerId,
            String role,
            String authorization);

    List<NpkMeasurementResponse> getForFarm(
            Long farmId,
            Long farmerId,
            String role,
            String authorization);

    List<NpkMeasurementResponse> search(
            Long farmId,
            Long plotId,
            UUID cropPlantingId,
            SoilTestingSeason season,
            Integer cropYear,
            LocalDate fromDate,
            LocalDate toDate,
            Long farmerId,
            String role,
            String authorization);
}
