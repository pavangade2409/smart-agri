package com.agri.crop.dto.response;

import com.agri.crop.enums.CropGrowthStage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CropPlantingResponse(
        UUID id,
        Long farmId,
        UUID cropId,
        String cropName,
        String variety,
        BigDecimal area,
        LocalDate sowingDate,
        CropGrowthStage growthStage,
        LocalDate harvestDate,
        BigDecimal harvestQuantity,
        boolean archived,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
