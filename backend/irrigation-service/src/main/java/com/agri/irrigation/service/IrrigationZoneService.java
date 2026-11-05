package com.agri.irrigation.service;

import com.agri.irrigation.client.FarmOwnershipClient;
import com.agri.irrigation.dto.response.IrrigationZoneResponse;
import com.agri.irrigation.entity.IrrigationZone;
import com.agri.irrigation.repository.IrrigationZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IrrigationZoneService {
    private final IrrigationZoneRepository zones;
    private final FarmOwnershipClient farmOwnershipClient;

    public IrrigationZoneService(
            IrrigationZoneRepository zones,
            FarmOwnershipClient farmOwnershipClient) {
        this.zones = zones;
        this.farmOwnershipClient = farmOwnershipClient;
    }

    @Transactional(readOnly = true)
    public List<IrrigationZoneResponse> getZones(
            String role,
            String authorization) {
        List<IrrigationZone> ownedZones;
        if ("ADMIN".equals(role)) {
            ownedZones = zones.findAll();
        } else {
            List<Long> farmIds = farmOwnershipClient.getOwnedFarmIds(authorization);
            ownedZones = farmIds.isEmpty()
                    ? List.of()
                    : zones.findAllByFarmIdIn(farmIds);
        }
        return ownedZones.stream().map(zone -> new IrrigationZoneResponse(
                zone.getId(),
                zone.getFarmId(),
                zone.getZoneCode(),
                zone.getName(),
                zone.getStatus(),
                zone.getPumpId(),
                zone.getValveId(),
                zone.getAreaAcres(),
                zone.getFlowRateLpm()
        )).toList();
    }
}
