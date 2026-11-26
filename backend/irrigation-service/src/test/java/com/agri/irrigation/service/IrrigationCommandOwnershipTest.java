package com.agri.irrigation.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.agri.irrigation.client.DeviceClient;
import com.agri.irrigation.client.FarmOwnershipClient;
import com.agri.irrigation.decision.IrrigationDecisionEngine;
import com.agri.irrigation.dto.request.IrrigationCommandRequest;
import com.agri.irrigation.entity.IrrigationZone;
import com.agri.irrigation.enums.CommandType;
import com.agri.irrigation.enums.ZoneStatus;
import com.agri.irrigation.exception.ResourceNotFoundException;
import com.agri.irrigation.repository.IrrigationExecutionRepository;
import com.agri.irrigation.repository.IrrigationZoneRepository;

@ExtendWith(MockitoExtension.class)
class IrrigationCommandOwnershipTest {
    @Mock
    private IrrigationZoneRepository zoneRepository;

    @Mock
    private IrrigationExecutionRepository executionRepository;

    @Mock
    private IrrigationDecisionEngine decisionEngine;

    @Mock
    private DeviceClient deviceClient;

    @Mock
    private FarmOwnershipClient farmOwnershipClient;

    @InjectMocks
    private IrrigationCommandServiceImpl commandService;

    @Test
    void farmerCannotExecuteCommandForUnownedFarm() {
        UUID zoneId = UUID.randomUUID();
        IrrigationZone zone = new IrrigationZone();
        zone.setId(zoneId);
        zone.setFarmId(23L);
        zone.setStatus(ZoneStatus.ACTIVE);

        IrrigationCommandRequest request = new IrrigationCommandRequest();
        request.setZoneId(zoneId);
        request.setCommandType(CommandType.START);
        request.setIdempotencyKey("test-command");

        when(zoneRepository.findById(zoneId)).thenReturn(Optional.of(zone));
        doThrow(new ResourceNotFoundException("Irrigation zone not found"))
                .when(farmOwnershipClient)
                .requireOwnedFarm(23L, 7L, "Bearer token");

        assertThrows(
                ResourceNotFoundException.class,
                () -> commandService.execute(request, 7L, "FARMER", "Bearer token")
        );

        verify(farmOwnershipClient).requireOwnedFarm(23L, 7L, "Bearer token");
        verify(executionRepository, never()).existsByIdempotencyKey(request.getIdempotencyKey());
        verifyNoInteractions(decisionEngine, deviceClient);
    }
}
