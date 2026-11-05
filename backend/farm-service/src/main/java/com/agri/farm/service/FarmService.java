package com.agri.farm.service;

import com.agri.farm.dto.FarmRequest;
import com.agri.farm.dto.FarmResponse;

import java.util.List;

public interface FarmService {

    FarmResponse createFarm(
            FarmRequest request,
            Long farmerId
    );

    FarmResponse getFarm(
            Long farmId,
            Long farmerId
    );

    List<FarmResponse> getFarmsByFarmer(
            Long farmerId
    );

    FarmResponse updateFarm(
            Long farmId,
            FarmRequest request,
            Long farmerId
    );

    void deleteFarm(
            Long farmId,
            Long farmerId
    );
}