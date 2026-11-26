package com.agri.farm.service.impl;

import com.agri.farm.dto.PlotRequest;
import com.agri.farm.dto.PlotResponse;
import com.agri.farm.entity.Plot;
import com.agri.farm.exception.ResourceNotFoundException;
import com.agri.farm.repository.FarmRepository;
import com.agri.farm.repository.PlotRepository;
import com.agri.farm.service.PlotService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PlotServiceImpl
        implements PlotService {

    private final PlotRepository plotRepository;

    private final FarmRepository farmRepository;

    public PlotServiceImpl(
            PlotRepository plotRepository,
            FarmRepository farmRepository) {

        this.plotRepository =
                plotRepository;

        this.farmRepository =
                farmRepository;
    }

    @Override
    public PlotResponse createPlot(
            PlotRequest request,
            Long farmerId) {

        validateFarm(
                request.farmId(),
                farmerId
        );

        Plot plot = new Plot();

        plot.setFarmId(
                request.farmId()
        );

        plot.setPlotName(
                request.plotName().trim()
        );

        plot.setAcres(
                request.acres()
        );

        Plot saved =
                plotRepository.save(plot);

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PlotResponse getPlot(
            Long plotId,
            Long farmerId) {

        return toResponse(
                findPlot(plotId, farmerId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlotResponse>
    getPlotsByFarm(
            Long farmId,
            Long farmerId) {

        validateFarm(farmId, farmerId);

        return plotRepository
                .findByFarmId(farmId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PlotResponse updatePlot(
            Long plotId,
            PlotRequest request,
            Long farmerId) {

        Plot plot =
                findPlot(plotId, farmerId);

        validateFarm(
                request.farmId(),
                farmerId
        );

        plot.setFarmId(
                request.farmId()
        );

        plot.setPlotName(
                request.plotName().trim()
        );

        plot.setAcres(
                request.acres()
        );

        Plot updated =
                plotRepository.save(plot);

        return toResponse(updated);
    }

    @Override
    public void deletePlot(
            Long plotId,
            Long farmerId) {

        Plot plot =
                findPlot(plotId, farmerId);

        plotRepository.delete(plot);
    }

    private Plot findPlot(
            Long plotId,
            Long farmerId) {

        Plot plot = plotRepository
                .findById(plotId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Plot not found"
                        )
                );
        validateFarm(plot.getFarmId(), farmerId);
        return plot;
    }

    private void validateFarm(
            Long farmId,
            Long farmerId) {

        farmRepository
                .findByIdAndFarmerId(farmId, farmerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Farm not found"
                        )
                );
    }

    private PlotResponse toResponse(
            Plot plot) {

        return new PlotResponse(
                plot.getId(),
                plot.getFarmId(),
                plot.getPlotName(),
                plot.getAcres(),
                plot.getCreatedAt(),
                plot.getUpdatedAt()
        );
    }
}