package com.agri.crop.dto.request;

import com.agri.crop.enums.CropGrowthStage;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateCropPlantingRequest(
        @NotNull Long farmId,
        @Size(max = 100) String variety,
        @NotNull @DecimalMin(value = "0.01") BigDecimal area,
        @NotNull @PastOrPresent LocalDate sowingDate,
        @NotNull CropGrowthStage growthStage,
        LocalDate harvestDate,
        @DecimalMin(value = "0.0") BigDecimal harvestQuantity
) {
}
