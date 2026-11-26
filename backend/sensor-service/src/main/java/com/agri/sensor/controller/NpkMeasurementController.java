package com.agri.sensor.controller;

import java.util.List;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.agri.sensor.dto.request.CreateNpkMeasurementRequest;
import com.agri.sensor.dto.response.NpkMeasurementResponse;
import com.agri.sensor.security.SensorPrincipal;
import com.agri.sensor.service.NpkMeasurementService;
import com.agri.sensor.enums.SoilTestingSeason;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/soil-health")
public class NpkMeasurementController {
    private final NpkMeasurementService service;

    public NpkMeasurementController(NpkMeasurementService service) {
        this.service = service;
    }

    @PostMapping("/measurements")
    public ResponseEntity<NpkMeasurementResponse> create(
            @Valid @RequestBody CreateNpkMeasurementRequest request,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(
                request, principal.userId(), principal.role(), authorization));
    }

    @GetMapping("/farms/{farmId}/npk")
    public ResponseEntity<List<NpkMeasurementResponse>> getForFarm(
            @PathVariable Long farmId,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.ok(service.getForFarm(
                farmId, principal.userId(), principal.role(), authorization));
    }

    @GetMapping("/measurements")
    public ResponseEntity<List<NpkMeasurementResponse>> search(
            @RequestParam(required = false) Long farmId,
            @RequestParam(required = false) Long plotId,
            @RequestParam(required = false) UUID cropPlantingId,
            @RequestParam(required = false) SoilTestingSeason season,
            @RequestParam(required = false) Integer cropYear,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.ok(service.search(
                farmId,
                plotId,
                cropPlantingId,
                season,
                cropYear,
                fromDate,
                toDate,
                principal.userId(),
                principal.role(),
                authorization));
    }
}
