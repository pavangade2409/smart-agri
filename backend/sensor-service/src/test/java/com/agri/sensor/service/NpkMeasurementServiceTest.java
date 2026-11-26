package com.agri.sensor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.agri.sensor.client.CropPlantingOwnershipClient;
import com.agri.sensor.client.FarmOwnershipClient;
import com.agri.sensor.dto.request.CreateNpkMeasurementRequest;
import com.agri.sensor.entity.NpkMeasurement;
import com.agri.sensor.enums.NpkMeasurementSource;
import com.agri.sensor.enums.SoilCropGrowthStage;
import com.agri.sensor.enums.SoilSamplingStage;
import com.agri.sensor.enums.SoilTestingSeason;
import com.agri.sensor.enums.SoilSamplingStage;
import com.agri.sensor.exception.ResourceNotFoundException;
import com.agri.sensor.repository.NpkMeasurementRepository;

@ExtendWith(MockitoExtension.class)
class NpkMeasurementServiceTest {
    @Mock
    private NpkMeasurementRepository measurements;

    @Mock
    private FarmOwnershipClient farmOwnershipClient;

    @Mock
    private CropPlantingOwnershipClient cropOwnershipClient;

    @InjectMocks
    private NpkMeasurementServiceImpl service;

    @Test
    void createsMeasurementForOwnedFarmAndCropPlanting() {
        UUID plantingId = UUID.randomUUID();
        CreateNpkMeasurementRequest request = request(
                plantingId, NpkMeasurementSource.LAB_ANALYSIS);
        doNothing().when(farmOwnershipClient)
                .requireOwnedFarm(8L, 3L, "Bearer token");
        doNothing().when(cropOwnershipClient)
                .requirePlantingOnFarm(plantingId, 8L, "Bearer token");
        when(measurements.save(any(NpkMeasurement.class))).thenAnswer(invocation -> {
            return invocation.getArgument(0);
        });

        var result = service.create(request, 3L, "FARMER", "Bearer token");

        ArgumentCaptor<NpkMeasurement> saved = ArgumentCaptor.forClass(NpkMeasurement.class);
        verify(measurements).save(saved.capture());
        assertEquals(8L, saved.getValue().getFarmId());
        assertEquals(plantingId, saved.getValue().getCropPlantingId());
        assertEquals(SoilTestingSeason.KHARIF, saved.getValue().getSeason());
        assertEquals(2026, saved.getValue().getCropYear());
        assertEquals(SoilSamplingStage.PRE_SOWING, saved.getValue().getSamplingStage());
        assertEquals("mg/kg", result.unit());
        assertEquals(NpkMeasurementSource.LAB_ANALYSIS, result.source());
    }

    @Test
    void refusesCropPlantingThatIsNotAssociatedWithFarm() {
        UUID plantingId = UUID.randomUUID();
        CreateNpkMeasurementRequest request = request(
                plantingId, NpkMeasurementSource.FARMER_ENTRY);
        doNothing().when(farmOwnershipClient)
                .requireOwnedFarm(8L, 3L, "Bearer token");
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("Crop planting not found for farm"))
                .when(cropOwnershipClient)
                .requirePlantingOnFarm(plantingId, 8L, "Bearer token");

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(request, 3L, "FARMER", "Bearer token"));

        verify(measurements, never()).save(any(NpkMeasurement.class));
    }

    @Test
    void rejectsNonFiniteValuesAndUnconfiguredSensorSource() {
        CreateNpkMeasurementRequest invalid = new CreateNpkMeasurementRequest(
                8L, null, null, SoilTestingSeason.KHARIF, 2026,
                SoilCropGrowthStage.PLANNED, SoilSamplingStage.PRE_SOWING,
                Double.NaN, 15.0, 20.0, null, null, null, "method",
                "mg/kg", OffsetDateTime.now(), NpkMeasurementSource.FARMER_ENTRY);
        assertThrows(IllegalArgumentException.class,
                () -> service.create(invalid, 3L, "FARMER", "Bearer token"));

        CreateNpkMeasurementRequest sensorSource = request(
                null, NpkMeasurementSource.SENSOR);
        doNothing().when(farmOwnershipClient)
                .requireOwnedFarm(8L, 3L, "Bearer token");
        assertThrows(IllegalArgumentException.class,
                () -> service.create(sensorSource, 3L, "FARMER", "Bearer token"));
        verify(measurements, never()).save(any(NpkMeasurement.class));
    }

    @Test
    void refusesFieldThatDoesNotBelongToSelectedFarm() {
        UUID plantingId = UUID.randomUUID();
        CreateNpkMeasurementRequest request = new CreateNpkMeasurementRequest(
                8L, 99L, plantingId, SoilTestingSeason.KHARIF, 2026,
                SoilCropGrowthStage.PLANNED, SoilSamplingStage.PRE_SOWING,
                42.0, 18.5, 27.0, null, null, null, "Olsen",
                "mg/kg", OffsetDateTime.now().minusHours(1), NpkMeasurementSource.LAB_ANALYSIS);
        doNothing().when(farmOwnershipClient)
                .requireOwnedFarm(8L, 3L, "Bearer token");
        doNothing().when(cropOwnershipClient)
                .requirePlantingOnFarm(plantingId, 8L, "Bearer token");
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("Field not found for farm"))
                .when(farmOwnershipClient)
                .requirePlotOnFarm(99L, 8L, "Bearer token");

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(request, 3L, "FARMER", "Bearer token"));

        verify(measurements, never()).save(any(NpkMeasurement.class));
    }

    @Test
    void searchesWithinOwnedFarmAndFiltersBySeasonYearAndDateRange() {
        NpkMeasurement row = new NpkMeasurement();
        row.setFarmId(8L);
        row.setSeason(SoilTestingSeason.RABI);
        row.setCropYear(2026);
        row.setTestDate(OffsetDateTime.parse("2026-01-15T10:00:00Z"));
        when(measurements.findAllByFarmIdInOrderByTestDateDesc(List.of(8L)))
                .thenReturn(List.of(row));
        doNothing().when(farmOwnershipClient)
                .requireOwnedFarm(8L, 3L, "Bearer token");

        var result = service.search(
                8L, null, null, SoilTestingSeason.RABI, 2026,
                LocalDate.parse("2026-01-01"), LocalDate.parse("2026-02-01"),
                3L, "FARMER", "Bearer token");

        assertEquals(1, result.size());
        assertEquals(SoilTestingSeason.RABI, result.get(0).season());
        assertEquals(2026, result.get(0).cropYear());
    }

    @Test
    void rejectsReversedDateRangeBeforeReadingRecords() {
        assertThrows(IllegalArgumentException.class, () -> service.search(
                8L, null, null, null, null,
                LocalDate.parse("2026-02-01"), LocalDate.parse("2026-01-01"),
                3L, "FARMER", "Bearer token"));
        verifyNoInteractions(measurements);
    }

    private CreateNpkMeasurementRequest request(
            UUID cropPlantingId, NpkMeasurementSource source) {
        return new CreateNpkMeasurementRequest(
                8L, null, cropPlantingId, SoilTestingSeason.KHARIF, 2026,
                SoilCropGrowthStage.PLANNED, SoilSamplingStage.PRE_SOWING,
                42.0, 18.5, 27.0, 6.5, 0.4, "dS/m", "Olsen",
                "mg/kg", OffsetDateTime.now().minusHours(1), source);
    }
}
