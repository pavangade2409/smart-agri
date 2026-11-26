package com.agri.sensor.dto.request;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.agri.sensor.enums.NpkMeasurementSource;
import com.agri.sensor.enums.SoilCropGrowthStage;
import com.agri.sensor.enums.SoilSamplingStage;
import com.agri.sensor.enums.SoilTestingSeason;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateNpkMeasurementRequest(
        @NotNull Long farmId,
        Long plotId,
        UUID cropPlantingId,
        @NotNull SoilTestingSeason season,
        @NotNull @jakarta.validation.constraints.Min(1900) @jakarta.validation.constraints.Max(2200)
        Integer cropYear,
        @NotNull SoilCropGrowthStage cropGrowthStage,
        @NotNull SoilSamplingStage samplingStage,
        @NotNull @DecimalMin("0.0") Double nitrogen,
        @NotNull @DecimalMin("0.0") Double phosphorus,
        @NotNull @DecimalMin("0.0") Double potassium,
        @jakarta.validation.constraints.DecimalMin("0.0")
        @jakarta.validation.constraints.DecimalMax("14.0") Double phValue,
        @DecimalMin("0.0") Double ecValue,
        @Size(max = 20) String ecUnit,
        @NotBlank @Size(max = 100) String testingMethod,
        @NotBlank @Size(max = 20) String unit,
        @NotNull OffsetDateTime testDate,
        @NotNull NpkMeasurementSource source
) {
}
