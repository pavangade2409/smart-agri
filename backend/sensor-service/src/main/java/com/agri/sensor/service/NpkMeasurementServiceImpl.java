package com.agri.sensor.service;

import java.time.OffsetDateTime;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agri.sensor.client.CropPlantingOwnershipClient;
import com.agri.sensor.client.FarmOwnershipClient;
import com.agri.sensor.dto.request.CreateNpkMeasurementRequest;
import com.agri.sensor.dto.response.NpkMeasurementResponse;
import com.agri.sensor.entity.NpkMeasurement;
import com.agri.sensor.enums.NpkMeasurementSource;
import com.agri.sensor.enums.SoilTestingSeason;
import com.agri.sensor.exception.ResourceNotFoundException;
import com.agri.sensor.repository.NpkMeasurementRepository;

@Service
@Transactional
public class NpkMeasurementServiceImpl implements NpkMeasurementService {
    private final NpkMeasurementRepository measurements;
    private final FarmOwnershipClient farmOwnershipClient;
    private final CropPlantingOwnershipClient cropOwnershipClient;

    public NpkMeasurementServiceImpl(
            NpkMeasurementRepository measurements,
            FarmOwnershipClient farmOwnershipClient,
            CropPlantingOwnershipClient cropOwnershipClient) {
        this.measurements = measurements;
        this.farmOwnershipClient = farmOwnershipClient;
        this.cropOwnershipClient = cropOwnershipClient;
    }

    @Override
    public NpkMeasurementResponse create(
            CreateNpkMeasurementRequest request,
            Long farmerId,
            String role,
            String authorization) {
        validateValues(request);
        if (!"ADMIN".equals(role)) {
            farmOwnershipClient.requireOwnedFarm(request.farmId(), farmerId, authorization);
        }
        if (request.cropPlantingId() != null) {
            cropOwnershipClient.requirePlantingOnFarm(
                    request.cropPlantingId(), request.farmId(), authorization);
        }
        if (request.plotId() != null) {
            farmOwnershipClient.requirePlotOnFarm(
                    request.plotId(), request.farmId(), authorization);
        }
        if (request.source() == NpkMeasurementSource.SENSOR) {
            throw new IllegalArgumentException(
                    "Sensor-sourced NPK ingestion is not configured; record verified farmer or lab results");
        }

        NpkMeasurement measurement = new NpkMeasurement();
        measurement.setFarmId(request.farmId());
        measurement.setPlotId(request.plotId());
        measurement.setCropPlantingId(request.cropPlantingId());
        measurement.setSeason(request.season());
        measurement.setCropYear(request.cropYear());
        measurement.setCropGrowthStage(request.cropGrowthStage());
        measurement.setSamplingStage(request.samplingStage());
        measurement.setNitrogen(request.nitrogen());
        measurement.setPhosphorus(request.phosphorus());
        measurement.setPotassium(request.potassium());
        measurement.setPhValue(request.phValue());
        measurement.setEcValue(request.ecValue());
        measurement.setEcUnit(normalize(request.ecUnit()));
        measurement.setTestingMethod(request.testingMethod().trim());
        measurement.setUnit(request.unit().trim());
        measurement.setMeasuredAt(request.testDate());
        measurement.setTestDate(request.testDate());
        measurement.setSource(request.source());
        measurement.setRecordedBy(farmerId);
        return toResponse(measurements.save(measurement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NpkMeasurementResponse> getForFarm(
            Long farmId,
            Long farmerId,
            String role,
            String authorization) {
        if (farmId == null || farmId <= 0) {
            throw new IllegalArgumentException("Farm ID must be positive");
        }
        if (!"ADMIN".equals(role)) {
            farmOwnershipClient.requireOwnedFarm(farmId, farmerId, authorization);
        }
        return measurements.findAllByFarmIdInOrderByTestDateDesc(List.of(farmId))
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NpkMeasurementResponse> search(
            Long farmId,
            Long plotId,
            UUID cropPlantingId,
            SoilTestingSeason season,
            Integer cropYear,
            LocalDate fromDate,
            LocalDate toDate,
            Long farmerId,
            String role,
            String authorization) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("Start date must be on or before end date");
        }
        if (cropYear != null && (cropYear < 1900 || cropYear > 2200)) {
            throw new IllegalArgumentException("Crop year must be between 1900 and 2200");
        }

        List<NpkMeasurement> ownedMeasurements;
        if ("ADMIN".equals(role)) {
            ownedMeasurements = measurements.findAll().stream()
                    .sorted(Comparator.comparing(
                            NpkMeasurement::getTestDate,
                            Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
        } else if (farmId != null) {
            if (farmId <= 0) {
                throw new IllegalArgumentException("Farm ID must be positive");
            }
            farmOwnershipClient.requireOwnedFarm(farmId, farmerId, authorization);
            ownedMeasurements = measurements.findAllByFarmIdInOrderByTestDateDesc(List.of(farmId));
        } else {
            List<Long> farmIds = farmOwnershipClient.getOwnedFarmIds(authorization);
            ownedMeasurements = farmIds.isEmpty()
                    ? List.of()
                    : measurements.findAllByFarmIdInOrderByTestDateDesc(farmIds);
        }

        return ownedMeasurements.stream()
                .filter(row -> plotId == null || plotId.equals(row.getPlotId()))
                .filter(row -> cropPlantingId == null || cropPlantingId.equals(row.getCropPlantingId()))
                .filter(row -> season == null || season == row.getSeason())
                .filter(row -> cropYear == null || cropYear.equals(row.getCropYear()))
                .filter(row -> fromDate == null || row.getTestDate() != null
                        && !row.getTestDate().toLocalDate().isBefore(fromDate))
                .filter(row -> toDate == null || row.getTestDate() != null
                        && !row.getTestDate().toLocalDate().isAfter(toDate))
                .map(this::toResponse)
                .toList();
    }

    private void validateValues(CreateNpkMeasurementRequest request) {
        if (request.farmId() == null || request.farmId() <= 0
                || request.nitrogen() == null || !Double.isFinite(request.nitrogen())
                || request.phosphorus() == null || !Double.isFinite(request.phosphorus())
                || request.potassium() == null || !Double.isFinite(request.potassium())
                || request.nitrogen() < 0 || request.phosphorus() < 0 || request.potassium() < 0
                || request.phValue() != null && (!Double.isFinite(request.phValue())
                        || request.phValue() < 0 || request.phValue() > 14)
                || request.ecValue() != null && (!Double.isFinite(request.ecValue())
                        || request.ecValue() < 0)
                || request.ecValue() != null && (request.ecUnit() == null || request.ecUnit().isBlank())
                || request.testDate() == null
                || request.testDate().isAfter(OffsetDateTime.now().plusMinutes(5))
                || request.season() == null
                || request.cropYear() == null || request.cropYear() < 1900 || request.cropYear() > 2200
                || request.cropGrowthStage() == null
                || request.samplingStage() == null
                || request.unit() == null || request.unit().isBlank()
                || request.testingMethod() == null || request.testingMethod().isBlank()
                || request.source() == null) {
            throw new IllegalArgumentException("Soil-test values, season, crop year, stage, method, or test date are invalid");
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private NpkMeasurementResponse toResponse(NpkMeasurement measurement) {
        return new NpkMeasurementResponse(
                measurement.getId(),
                measurement.getFarmId(),
                measurement.getPlotId(),
                measurement.getCropPlantingId(),
                measurement.getSeason(),
                measurement.getCropYear(),
                measurement.getCropGrowthStage(),
                measurement.getSamplingStage(),
                measurement.getNitrogen(),
                measurement.getPhosphorus(),
                measurement.getPotassium(),
                measurement.getPhValue(),
                measurement.getEcValue(),
                measurement.getEcUnit(),
                measurement.getTestingMethod(),
                measurement.getUnit(),
                measurement.getTestDate() == null ? measurement.getMeasuredAt() : measurement.getTestDate(),
                measurement.getSource(),
                measurement.getRecordedBy());
    }
}
