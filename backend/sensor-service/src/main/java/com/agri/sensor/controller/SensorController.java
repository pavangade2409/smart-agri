package com.agri.sensor.controller;

import java.util.UUID;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.agri.sensor.dto.request.CreateSensorRequest;
import com.agri.sensor.dto.response.SensorResponse;
import com.agri.sensor.dto.response.SensorObservationResponse;
import com.agri.sensor.service.SensorService;
import com.agri.sensor.security.SensorPrincipal;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/v1/sensors")
public class SensorController {

    private final SensorService sensorService;

    public SensorController(
            SensorService sensorService) {

        this.sensorService =
                sensorService;
    }

    @PostMapping
    public ResponseEntity<SensorResponse> create(
            @Valid
            @RequestBody CreateSensorRequest request,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        sensorService.create(
                                request,
                                principal.userId(),
                                principal.role(),
                                authorization
                        )
                );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SensorResponse> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return ResponseEntity.ok(
                sensorService.getById(
                        id,
                        principal.userId(),
                        principal.role(),
                        authorization
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<SensorResponse>> getAll(
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.ok(sensorService.getAll(
                principal.userId(),
                principal.role(),
                authorization
        ));
    }
    @GetMapping("/farm/{farmId}/zone/{zoneId}")
    public ResponseEntity<SensorResponse> getByFarmAndZone(
            @PathVariable Long farmId,
            @PathVariable UUID zoneId,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return ResponseEntity.ok(
                sensorService.getSensorByFarmAndZone(
                        farmId,
                        zoneId,
                        principal.userId(),
                        principal.role(),
                        authorization
                )
        );
    }

    @GetMapping("/farm/{farmId}/latest-readings")
    public ResponseEntity<List<SensorObservationResponse>> getLatestReadingsForFarm(
            @PathVariable Long farmId,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.ok(sensorService.getLatestReadingsForFarm(
                farmId,
                principal.userId(),
                principal.role(),
                authorization
        ));
    }
}
