package com.agri.sensor.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agri.sensor.dto.request.SensorReadingRequest;
import com.agri.sensor.dto.response.SensorReadingResponse;
import com.agri.sensor.entity.Sensor;
import com.agri.sensor.entity.SensorReading;
import com.agri.sensor.client.FarmOwnershipClient;
import com.agri.sensor.enums.ReadingStatus;
import com.agri.sensor.enums.SensorStatus;
import com.agri.sensor.exception.ResourceNotFoundException;
import com.agri.sensor.repository.SensorReadingRepository;
import com.agri.sensor.repository.SensorRepository;

@Service
@Transactional
public class SensorReadingServiceImpl
        implements SensorReadingService {

    private final SensorRepository sensorRepository;

    private final SensorReadingRepository
            readingRepository;
    private final FarmOwnershipClient farmOwnershipClient;

    public SensorReadingServiceImpl(
            SensorRepository sensorRepository,
            SensorReadingRepository readingRepository,
            FarmOwnershipClient farmOwnershipClient) {

        this.sensorRepository =
                sensorRepository;

        this.readingRepository =
                readingRepository;
        this.farmOwnershipClient = farmOwnershipClient;
    }

    @Override
    public SensorReadingResponse record(
            SensorReadingRequest request,
            Long farmerId,
            String role,
            String authorization) {

        UUID sensorId = request.getSensorId();
		Sensor sensor =
                sensorRepository.findById(
                        sensorId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sensor not found: "
                                        + sensorId
                        )
                );
        requireSensorAccess(sensor, farmerId, role, authorization);

        if (sensor.getStatus()
                != SensorStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Sensor is not active"
            );
        }

        if (request.getValue() == null) {

            throw new IllegalArgumentException(
                    "Sensor value is required"
            );
        }
        if (!Double.isFinite(request.getValue())
                || request.getMeasuredAt() == null
                || request.getMeasuredAt().isAfter(
                        java.time.OffsetDateTime.now().plusMinutes(5))) {
            throw new IllegalArgumentException(
                    "Sensor reading value or timestamp is invalid"
            );
        }

        SensorReading reading =
                new SensorReading();

        reading.setSensorId(
                sensor.getId()
        );

        reading.setValue(
                request.getValue()
        );

        reading.setUnit(
                sensor.getUnit()
        );

        reading.setMeasuredAt(
                request.getMeasuredAt()
        );

        reading.setStatus(
                ReadingStatus.VALID
        );

        SensorReading saved =
                readingRepository.save(
                        reading
                );

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SensorReadingResponse getLatest(
            UUID sensorId,
            Long farmerId,
            String role,
            String authorization) {

        Sensor sensor = sensorRepository.findById(sensorId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sensor not found: "
                                        + sensorId
                        )
                );
        requireSensorAccess(sensor, farmerId, role, authorization);

        SensorReading reading =
                readingRepository
                        .findTopBySensorIdOrderByMeasuredAtDesc(
                                sensorId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "No reading found for sensor: "
                                                + sensorId
                                )
                        );

        return toResponse(reading);
    }

    private SensorReadingResponse toResponse(
            SensorReading reading) {

        SensorReadingResponse response =
                new SensorReadingResponse();

        response.setId(
                reading.getId()
        );

        response.setSensorId(
                reading.getSensorId()
        );

        response.setValue(
                reading.getValue()
        );

        response.setUnit(
                reading.getUnit()
        );

        response.setMeasuredAt(
                reading.getMeasuredAt()
        );

        response.setStatus(
                reading.getStatus()
        );

        return response;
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
}