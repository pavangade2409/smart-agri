package com.agri.sensor.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.agri.sensor.enums.NpkMeasurementSource;
import com.agri.sensor.enums.SoilCropGrowthStage;
import com.agri.sensor.enums.SoilSamplingStage;
import com.agri.sensor.enums.SoilTestingSeason;

public record NpkMeasurementResponse(
        UUID id,
        Long farmId,
        Long plotId,
        UUID cropPlantingId,
        SoilTestingSeason season,
        Integer cropYear,
        SoilCropGrowthStage cropGrowthStage,
        SoilSamplingStage samplingStage,
        Double nitrogen,
        Double phosphorus,
        Double potassium,
        Double phValue,
        Double ecValue,
        String ecUnit,
        String testingMethod,
        String unit,
        OffsetDateTime testDate,
        NpkMeasurementSource source,
        Long recordedBy
) {
}
