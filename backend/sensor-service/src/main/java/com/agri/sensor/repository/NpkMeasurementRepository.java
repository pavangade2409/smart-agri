package com.agri.sensor.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agri.sensor.entity.NpkMeasurement;

public interface NpkMeasurementRepository extends JpaRepository<NpkMeasurement, UUID> {
    List<NpkMeasurement> findAllByFarmIdOrderByMeasuredAtDesc(Long farmId);
    List<NpkMeasurement> findAllByFarmIdInOrderByTestDateDesc(List<Long> farmIds);
}
