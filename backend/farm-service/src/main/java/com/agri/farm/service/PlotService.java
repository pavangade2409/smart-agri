package com.agri.farm.service;

import com.agri.farm.dto.PlotRequest;
import com.agri.farm.dto.PlotResponse;

import java.util.List;

public interface PlotService {

    PlotResponse createPlot(
            PlotRequest request,
            Long farmerId
    );

    PlotResponse getPlot(
            Long plotId,
            Long farmerId
    );

    List<PlotResponse> getPlotsByFarm(
            Long farmId,
            Long farmerId
    );

    PlotResponse updatePlot(
            Long plotId,
            PlotRequest request,
            Long farmerId
    );

    void deletePlot(
            Long plotId,
            Long farmerId
    );
}