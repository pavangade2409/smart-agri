package com.agri.sensor.dto.response;

import com.agri.sensor.enums.ReadingStatus;
import com.agri.sensor.enums.SensorStatus;
import com.agri.sensor.enums.SensorType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SensorObservationResponse(
        UUID sensorId,
        String sensorCode,
        SensorType sensorType,
        String unit,
        SensorStatus sensorStatus,
        Double value,
        OffsetDateTime measuredAt,
        ReadingStatus readingStatus) {
}
