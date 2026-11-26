package com.agri.crop.service;

import com.agri.crop.client.FarmOwnershipClient;
import com.agri.crop.dto.request.CreateCropPlantingRequest;
import com.agri.crop.entity.Crop;
import com.agri.crop.entity.CropPlanting;
import com.agri.crop.enums.CropGrowthStage;
import com.agri.crop.enums.CropSeason;
import com.agri.crop.enums.CropStatus;
import com.agri.crop.enums.CropType;
import com.agri.crop.exception.CropNotFoundException;
import com.agri.crop.repository.CropPlantingRepository;
import com.agri.crop.repository.CropRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CropPlantingServiceTest {

    @Mock
    private CropPlantingRepository plantingRepository;

    @Mock
    private CropRepository cropRepository;

    @Mock
    private FarmOwnershipClient farmOwnershipClient;

    private CropPlantingService service;

    @BeforeEach
    void setUp() {
        service = new CropPlantingServiceImpl(
                plantingRepository,
                cropRepository,
                farmOwnershipClient
        );
    }

    @Test
    void createsCropPlantingForAuthenticatedOwner() {
        UUID cropId = UUID.randomUUID();
        Crop crop = new Crop();
        crop.setId(cropId);
        crop.setName("Wheat");
        crop.setStatus(CropStatus.ACTIVE);
        when(cropRepository.findById(cropId)).thenReturn(Optional.of(crop));
        when(plantingRepository.save(any(CropPlanting.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CreateCropPlantingRequest request = new CreateCropPlantingRequest(
                7L,
                cropId,
                " HD-2967 ",
                new BigDecimal("2.50"),
                LocalDate.of(2026, 10, 1),
                CropGrowthStage.SEEDING,
                null,
                null
        );

        var result = service.create(request, 42L, "Bearer jwt");

        ArgumentCaptor<CropPlanting> plantingCaptor =
                ArgumentCaptor.forClass(CropPlanting.class);
        verify(plantingRepository).save(plantingCaptor.capture());
        verify(farmOwnershipClient).requireOwnedFarm(7L, 42L, "Bearer jwt");
        CropPlanting saved = plantingCaptor.getValue();
        assertEquals(42L, saved.getFarmerId());
        assertEquals(7L, saved.getFarmId());
        assertEquals("HD-2967", saved.getVariety());
        assertEquals("Wheat", result.cropName());
    }

    @Test
    void rejectsInactiveCatalogCrop() {
        UUID cropId = UUID.randomUUID();
        Crop crop = new Crop();
        crop.setStatus(CropStatus.INACTIVE);
        when(cropRepository.findById(cropId)).thenReturn(Optional.of(crop));
        CreateCropPlantingRequest request = new CreateCropPlantingRequest(
                7L,
                cropId,
                null,
                BigDecimal.ONE,
                LocalDate.of(2026, 10, 1),
                CropGrowthStage.PLANNED,
                null,
                null
        );

        assertThrows(
                CropNotFoundException.class,
                () -> service.create(request, 42L, "Bearer jwt")
        );
    }

    @Test
    void rejectsHarvestDateBeforeSowingDate() {
        UUID cropId = UUID.randomUUID();
        Crop crop = new Crop();
        crop.setId(cropId);
        crop.setName("Wheat");
        crop.setStatus(CropStatus.ACTIVE);
        when(cropRepository.findById(cropId)).thenReturn(Optional.of(crop));
        CreateCropPlantingRequest request = new CreateCropPlantingRequest(
                7L,
                cropId,
                null,
                BigDecimal.ONE,
                LocalDate.of(2026, 10, 10),
                CropGrowthStage.HARVESTED,
                LocalDate.of(2026, 10, 1),
                BigDecimal.ONE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.create(request, 42L, "Bearer jwt")
        );
    }
}
