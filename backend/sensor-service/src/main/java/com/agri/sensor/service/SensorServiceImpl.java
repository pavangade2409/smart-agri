package com.agri.sensor.service;

import java.util.UUID;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agri.sensor.dto.request.CreateSensorRequest;
import com.agri.sensor.dto.response.SensorResponse;
import com.agri.sensor.dto.response.SensorObservationResponse;
import com.agri.sensor.client.FarmOwnershipClient;
import com.agri.sensor.entity.Sensor;
import com.agri.sensor.enums.SensorStatus;
import com.agri.sensor.exception.ResourceNotFoundException;
import com.agri.sensor.repository.SensorRepository;
import com.agri.sensor.repository.SensorReadingRepository;
import com.agri.sensor.entity.SensorReading;

@Service
@Transactional
public class SensorServiceImpl
        implements SensorService {

    private final SensorRepository sensorRepository;
    private final FarmOwnershipClient farmOwnershipClient;
    private final SensorReadingRepository readingRepository;

    public SensorServiceImpl(
            SensorRepository sensorRepository,
            FarmOwnershipClient farmOwnershipClient,
            SensorReadingRepository readingRepository) {
        this.sensorRepository = sensorRepository;
        this.farmOwnershipClient = farmOwnershipClient;
        this.readingRepository = readingRepository;
    }

    @Override
    public SensorResponse create(
            CreateSensorRequest request,
            Long farmerId,
            String role,
            String authorization) {
        if (!"ADMIN".equals(role)) {
            farmOwnershipClient.requireOwnedFarm(
                    request.getFarmId(),
                    farmerId,
                    authorization
            );
        }

        String sensorCode =
                request.getSensorCode()
                        .trim()
                        .toUpperCase();

        if (sensorRepository
                .existsBySensorCode(sensorCode)) {

            throw new IllegalArgumentException(
                    "Sensor code already exists: "
                            + sensorCode
            );
        }

        Sensor sensor = new Sensor();

        sensor.setSensorCode(sensorCode);
        sensor.setFarmId(request.getFarmId());
        sensor.setZoneId(request.getZoneId());
        sensor.setSensorType(
                request.getSensorType()
        );
        sensor.setUnit(
                request.getUnit()
        );
        sensor.setDeviceId(
                request.getDeviceId()
        );
        sensor.setStatus(
                SensorStatus.ACTIVE
        );

        Sensor saved =
                sensorRepository.save(sensor);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SensorResponse getById(
            UUID id,
            Long farmerId,
            String role,
            String authorization) {

        Sensor sensor =
                sensorRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sensor not found: "
                                                + id
                                )
                        );
        requireSensorAccess(sensor, farmerId, role, authorization);
        return toResponse(sensor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SensorResponse> getAll(
            Long farmerId,
            String role,
            String authorization) {
        List<Sensor> sensors;
        if ("ADMIN".equals(role)) {
            sensors = sensorRepository.findAll();
        } else {
            List<Long> farmIds = farmOwnershipClient.getOwnedFarmIds(authorization);
            sensors = farmIds.isEmpty()
                            ? List.of()
                            : sensorRepository.findAllByFarmIdIn(farmIds);
        }
        return sensors
                        .stream()
                        .map(this::toResponse)
                        .toList();
    }

    private SensorResponse toResponse(
            Sensor sensor) {

        SensorResponse response =
                new SensorResponse();

        response.setId(
                sensor.getId()
        );

        response.setSensorCode(
                sensor.getSensorCode()
        );

        response.setFarmId(
                sensor.getFarmId()
        );

        response.setZoneId(
                sensor.getZoneId()
        );

        response.setSensorType(
                sensor.getSensorType()
        );

        response.setUnit(
                sensor.getUnit()
        );

        response.setDeviceId(
                sensor.getDeviceId()
        );

        response.setStatus(
                sensor.getStatus()
        );

        response.setCreatedAt(
                sensor.getCreatedAt()
        );

        response.setUpdatedAt(
                sensor.getUpdatedAt()
        );

        return response;
    }
    @Override
    @Transactional(readOnly = true)
    public SensorResponse getSensorByFarmAndZone(
            Long farmId,
            UUID zoneId,
            Long farmerId,
            String role,
            String authorization) {
        if (!"ADMIN".equals(role)) {
            farmOwnershipClient.requireOwnedFarm(farmId, farmerId, authorization);
        }

        Sensor sensor =
                sensorRepository
                        .findFirstByFarmIdAndZoneIdAndStatus(
                                farmId,
                                zoneId,
                                SensorStatus.ACTIVE
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Active sensor not found for farm: "
                                                + farmId
                                                + ", zone: "
                                                + zoneId
                                )
                        );

        return toResponse(sensor);
    }

    private void requireSensorAccess(
            Sensor sensor,
            Long farmerId,
            String role,
            String authorization) {
        if (!"ADMIN".equals(role)) {
            if (sensor.getFarmId() == null) {
                throw new ResourceNotFoundException("Sensor not found");
            }
            farmOwnershipClient.requireOwnedFarm(
                    sensor.getFarmId(),
                    farmerId,
                    authorization
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<SensorObservationResponse> getLatestReadingsForFarm(
            Long farmId,
            Long farmerId,
            String role,
            String authorization) {
        if (!"ADMIN".equals(role)) {
            farmOwnershipClient.requireOwnedFarm(farmId, farmerId, authorization);
        }
        return sensorRepository.findAllByFarmIdIn(List.of(farmId)).stream()
                .map(sensor -> {
                    SensorReading reading = readingRepository
                            .findTopBySensorIdOrderByMeasuredAtDesc(sensor.getId())
                            .orElse(null);
                    return new SensorObservationResponse(
                            sensor.getId(),
                            sensor.getSensorCode(),
                            sensor.getSensorType(),
                            sensor.getUnit(),
                            sensor.getStatus(),
                            reading == null ? null : reading.getValue(),
                            reading == null ? null : reading.getMeasuredAt(),
                            reading == null ? null : reading.getStatus()
                    );
                })
                .toList();
    }
}
