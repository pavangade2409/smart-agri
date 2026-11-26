package com.agri.farm.controller;

import com.agri.farm.dto.PlotRequest;
import com.agri.farm.dto.PlotResponse;
import com.agri.farm.security.FarmerPrincipal;
import com.agri.farm.service.PlotService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plots")
public class PlotController {

    private final PlotService plotService;

    public PlotController(
            PlotService plotService) {

        this.plotService =
                plotService;
    }

    @PostMapping
    public ResponseEntity<PlotResponse>
    createPlot(
            @Valid
            @RequestBody
            PlotRequest request,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        plotService.createPlot(
                                request,
                                principal.userId()
                        )
                );
    }

    @GetMapping("/{plotId}")
    public ResponseEntity<PlotResponse>
    getPlot(
            @PathVariable Long plotId,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity.ok(
                plotService.getPlot(
                        plotId,
                        principal.userId()
                )
        );
    }

    @GetMapping("/farm/{farmId}")
    public ResponseEntity<List<PlotResponse>>
    getPlotsByFarm(
            @PathVariable Long farmId,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity.ok(
                plotService.getPlotsByFarm(
                        farmId,
                        principal.userId()
                )
        );
    }

    @PutMapping("/{plotId}")
    public ResponseEntity<PlotResponse>
    updatePlot(
            @PathVariable Long plotId,

            @Valid
            @RequestBody
            PlotRequest request,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity.ok(
                plotService.updatePlot(
                        plotId,
                        request,
                        principal.userId()
                )
        );
    }

    @DeleteMapping("/{plotId}")
    public ResponseEntity<Void>
    deletePlot(
            @PathVariable Long plotId,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        plotService.deletePlot(
                plotId,
                principal.userId()
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}