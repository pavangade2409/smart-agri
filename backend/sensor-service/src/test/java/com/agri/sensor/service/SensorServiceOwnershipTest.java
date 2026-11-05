package com.agri.sensor.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.agri.sensor.client.FarmOwnershipClient;
import com.agri.sensor.entity.Sensor;
import com.agri.sensor.exception.ResourceNotFoundException;
import com.agri.sensor.repository.SensorReadingRepository;
import com.agri.sensor.repository.SensorRepository;

@ExtendWith(MockitoExtension.class)
class SensorServiceOwnershipTest {
    @Mock
    private SensorRepository sensorRepository;

    @Mock
    private FarmOwnershipClient farmOwnershipClient;

    @Mock
    private SensorReadingRepository readingRepository;

    @InjectMocks
    private SensorServiceImpl sensorService;

    @Test
    void farmerCannotReadSensorFromUnownedFarm() {
        UUID sensorId = UUID.randomUUID();
        Sensor sensor = new Sensor();
        sensor.setId(sensorId);
        sensor.setFarmId(23L);
        when(sensorRepository.findById(sensorId)).thenReturn(Optional.of(sensor));
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("Sensor or farm not found"))
                .when(farmOwnershipClient)
                .requireOwnedFarm(23L, 7L, "Bearer token");

        assertThrows(
                ResourceNotFoundException.class,
                () -> sensorService.getById(sensorId, 7L, "FARMER", "Bearer token")
        );

        verify(farmOwnershipClient).requireOwnedFarm(23L, 7L, "Bearer token");
    }
}
