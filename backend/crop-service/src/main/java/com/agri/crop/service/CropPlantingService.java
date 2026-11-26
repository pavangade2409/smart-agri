package com.agri.crop.service;

import com.agri.crop.dto.request.CreateCropPlantingRequest;
import com.agri.crop.dto.request.UpdateCropPlantingRequest;
import com.agri.crop.dto.response.CropPlantingResponse;

import java.util.List;
import java.util.UUID;

public interface CropPlantingService {

    CropPlantingResponse create(
            CreateCropPlantingRequest request,
            Long farmerId,
            String authorization
    );

    List<CropPlantingResponse> getMine(Long farmerId);

    CropPlantingResponse update(
            UUID id,
            UpdateCropPlantingRequest request,
            Long farmerId,
            String authorization
    );

    void archive(UUID id, Long farmerId);
}
