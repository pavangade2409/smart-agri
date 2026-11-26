package com.agri.farm.repository;

import com.agri.farm.entity.Farm;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FarmRepository
        extends JpaRepository<Farm, Long> {

    List<Farm> findByFarmerId(
            Long farmerId
    );

    java.util.Optional<Farm> findByIdAndFarmerId(
            Long id,
            Long farmerId
    );
}