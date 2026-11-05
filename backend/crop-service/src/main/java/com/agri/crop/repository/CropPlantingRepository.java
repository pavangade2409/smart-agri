package com.agri.crop.repository;

import com.agri.crop.entity.CropPlanting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CropPlantingRepository
        extends JpaRepository<CropPlanting, UUID> {

    List<CropPlanting> findByFarmerIdAndArchivedFalseOrderBySowingDateDesc(
            Long farmerId
    );

    Optional<CropPlanting> findByIdAndFarmerId(UUID id, Long farmerId);
}
