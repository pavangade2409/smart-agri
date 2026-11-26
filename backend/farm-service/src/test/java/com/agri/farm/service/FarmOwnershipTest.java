package com.agri.farm.service;

import com.agri.farm.entity.Plot;
import com.agri.farm.dto.PlotRequest;
import com.agri.farm.exception.ResourceNotFoundException;
import com.agri.farm.repository.FarmRepository;
import com.agri.farm.repository.PlotRepository;
import com.agri.farm.service.impl.FarmServiceImpl;
import com.agri.farm.service.impl.PlotServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FarmOwnershipTest {

    @Mock
    private FarmRepository farmRepository;

    @Mock
    private PlotRepository plotRepository;

    @Test
    void farmLookupIsScopedToAuthenticatedFarmer() {
        when(farmRepository.findByIdAndFarmerId(12L, 34L))
                .thenReturn(Optional.empty());
        FarmService service = new FarmServiceImpl(farmRepository);

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getFarm(12L, 34L)
        );
        verify(farmRepository).findByIdAndFarmerId(12L, 34L);
    }

    @Test
    void plotLookupChecksOwnershipOfItsFarm() {
        Plot plot = new Plot();
        plot.setFarmId(56L);
        when(plotRepository.findById(12L)).thenReturn(Optional.of(plot));
        when(farmRepository.findByIdAndFarmerId(56L, 34L))
                .thenReturn(Optional.empty());
        PlotService service = new PlotServiceImpl(
                plotRepository,
                farmRepository
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getPlot(12L, 34L)
        );
        verify(farmRepository).findByIdAndFarmerId(56L, 34L);
    }

    @Test
    void plotCreationRejectsFarmOwnedByAnotherFarmer() {
        when(farmRepository.findByIdAndFarmerId(56L, 34L))
                .thenReturn(Optional.empty());
        PlotService service = new PlotServiceImpl(
                plotRepository,
                farmRepository
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.createPlot(
                        new PlotRequest(56L, "North", 2.0),
                        34L
                )
        );
    }
}
