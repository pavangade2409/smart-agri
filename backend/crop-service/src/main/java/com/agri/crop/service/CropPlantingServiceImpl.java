package com.agri.crop.service;

import com.agri.crop.client.FarmOwnershipClient;
import com.agri.crop.dto.request.CreateCropPlantingRequest;
import com.agri.crop.dto.request.UpdateCropPlantingRequest;
import com.agri.crop.dto.response.CropPlantingResponse;
import com.agri.crop.entity.Crop;
import com.agri.crop.entity.CropPlanting;
import com.agri.crop.enums.CropStatus;
import com.agri.crop.exception.CropNotFoundException;
import com.agri.crop.repository.CropPlantingRepository;
import com.agri.crop.repository.CropRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CropPlantingServiceImpl implements CropPlantingService {

    private final CropPlantingRepository plantingRepository;
    private final CropRepository cropRepository;
    private final FarmOwnershipClient farmOwnershipClient;

    public CropPlantingServiceImpl(
            CropPlantingRepository plantingRepository,
            CropRepository cropRepository,
            FarmOwnershipClient farmOwnershipClient) {
        this.plantingRepository = plantingRepository;
        this.cropRepository = cropRepository;
        this.farmOwnershipClient = farmOwnershipClient;
    }

    @Override
    public CropPlantingResponse create(
            CreateCropPlantingRequest request,
            Long farmerId,
            String authorization) {
        farmOwnershipClient.requireOwnedFarm(
                request.farmId(),
                farmerId,
                authorization
        );
        Crop crop = findActiveCrop(request.cropId());
        validateHarvest(request.sowingDate(), request.harvestDate());

        CropPlanting planting = new CropPlanting();
        planting.setFarmerId(farmerId);
        planting.setFarmId(request.farmId());
        planting.setCropId(crop.getId());
        planting.setVariety(normalize(request.variety()));
        planting.setArea(request.area());
        planting.setSowingDate(request.sowingDate());
        planting.setGrowthStage(request.growthStage());
        planting.setHarvestDate(request.harvestDate());
        planting.setHarvestQuantity(request.harvestQuantity());
        return toResponse(plantingRepository.save(planting), crop.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CropPlantingResponse> getMine(Long farmerId) {
        return plantingRepository
                .findByFarmerIdAndArchivedFalseOrderBySowingDateDesc(farmerId)
                .stream()
                .map(planting -> toResponse(
                        planting,
                        cropRepository.findById(planting.getCropId())
                                .map(Crop::getName)
                                .orElse("Catalog crop unavailable")
                ))
                .toList();
    }

    @Override
    public CropPlantingResponse update(
            UUID id,
            UpdateCropPlantingRequest request,
            Long farmerId,
            String authorization) {
        CropPlanting planting = findOwnedActivePlanting(id, farmerId);
        farmOwnershipClient.requireOwnedFarm(
                request.farmId(),
                farmerId,
                authorization
        );
        validateHarvest(request.sowingDate(), request.harvestDate());

        planting.setFarmId(request.farmId());
        planting.setVariety(normalize(request.variety()));
        planting.setArea(request.area());
        planting.setSowingDate(request.sowingDate());
        planting.setGrowthStage(request.growthStage());
        planting.setHarvestDate(request.harvestDate());
        planting.setHarvestQuantity(request.harvestQuantity());
        Crop crop = cropRepository.findById(planting.getCropId())
                .orElseThrow(() -> new CropNotFoundException(
                        "Catalog crop not found"
                ));
        return toResponse(plantingRepository.save(planting), crop.getName());
    }

    @Override
    public void archive(UUID id, Long farmerId) {
        CropPlanting planting = findOwnedActivePlanting(id, farmerId);
        planting.setArchived(true);
        plantingRepository.save(planting);
    }

    private Crop findActiveCrop(UUID cropId) {
        return cropRepository.findById(cropId)
                .filter(crop -> crop.getStatus() == CropStatus.ACTIVE)
                .orElseThrow(() -> new CropNotFoundException(
                        "Active catalog crop not found"
                ));
    }

    private CropPlanting findOwnedActivePlanting(UUID id, Long farmerId) {
        return plantingRepository.findByIdAndFarmerId(id, farmerId)
                .filter(planting -> !planting.isArchived())
                .orElseThrow(() -> new CropNotFoundException(
                        "Crop planting not found"
                ));
    }

    private void validateHarvest(LocalDate sowingDate, LocalDate harvestDate) {
        if (harvestDate != null && harvestDate.isBefore(sowingDate)) {
            throw new IllegalArgumentException(
                    "Harvest date cannot be before sowing date"
            );
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private CropPlantingResponse toResponse(
            CropPlanting planting,
            String cropName) {
        return new CropPlantingResponse(
                planting.getId(),
                planting.getFarmId(),
                planting.getCropId(),
                cropName,
                planting.getVariety(),
                planting.getArea(),
                planting.getSowingDate(),
                planting.getGrowthStage(),
                planting.getHarvestDate(),
                planting.getHarvestQuantity(),
                planting.isArchived(),
                planting.getCreatedAt(),
                planting.getUpdatedAt()
        );
    }
}
