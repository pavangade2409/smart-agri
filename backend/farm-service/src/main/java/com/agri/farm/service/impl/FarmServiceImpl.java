package com.agri.farm.service.impl;

import com.agri.farm.dto.FarmRequest;
import com.agri.farm.dto.FarmResponse;
import com.agri.farm.entity.Farm;
import com.agri.farm.exception.ResourceNotFoundException;
import com.agri.farm.repository.FarmRepository;
import com.agri.farm.service.FarmService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FarmServiceImpl
        implements FarmService {

    private final FarmRepository farmRepository;

    public FarmServiceImpl(
            FarmRepository farmRepository) {

        this.farmRepository =
                farmRepository;
    }

    @Override
    public FarmResponse createFarm(
            FarmRequest request,
            Long farmerId) {

        Farm farm = new Farm();

        farm.setFarmerId(farmerId);

        farm.setFarmName(
                request.farmName().trim()
        );

        farm.setLatitude(
                request.latitude()
        );

        farm.setLongitude(
                request.longitude()
        );

        farm.setTotalAcres(
                request.totalAcres()
        );

        Farm saved =
                farmRepository.save(farm);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public FarmResponse getFarm(
            Long farmId,
            Long farmerId) {

        Farm farm =
                findFarm(farmId, farmerId);

        return toResponse(farm);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FarmResponse>
    getFarmsByFarmer(
            Long farmerId) {

        return farmRepository
                .findByFarmerId(farmerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public FarmResponse updateFarm(
            Long farmId,
            FarmRequest request,
            Long farmerId) {

        Farm farm =
                findFarm(farmId, farmerId);

        farm.setFarmName(
                request.farmName().trim()
        );

        farm.setLatitude(
                request.latitude()
        );

        farm.setLongitude(
                request.longitude()
        );

        farm.setTotalAcres(
                request.totalAcres()
        );

        Farm updated =
                farmRepository.save(farm);

        return toResponse(updated);
    }

    @Override
    public void deleteFarm(
            Long farmId,
            Long farmerId) {

        Farm farm =
                findFarm(farmId, farmerId);

        farmRepository.delete(farm);
    }

    private Farm findFarm(
            Long farmId,
            Long farmerId) {

        return farmRepository
                .findByIdAndFarmerId(farmId, farmerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Farm not found"
                        )
                );
    }

    private FarmResponse toResponse(
            Farm farm) {

        return new FarmResponse(
                farm.getId(),
                farm.getFarmerId(),
                farm.getFarmName(),
                farm.getLatitude(),
                farm.getLongitude(),
                farm.getTotalAcres(),
                farm.getCreatedAt(),
                farm.getUpdatedAt()
        );
    }
}