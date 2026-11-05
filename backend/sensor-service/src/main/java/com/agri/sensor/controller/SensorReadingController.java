package com.agri.sensor.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.agri.sensor.dto.request.SensorReadingRequest;
import com.agri.sensor.dto.response.SensorReadingResponse;
import com.agri.sensor.service.SensorReadingService;
import com.agri.sensor.security.SensorPrincipal;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/v1/sensor-readings")
public class SensorReadingController {

    private final SensorReadingService readingService;

    public SensorReadingController(
            SensorReadingService readingService) {

        this.readingService =
                readingService;
    }

    @PostMapping
    public ResponseEntity<SensorReadingResponse> record(
            @Valid
            @RequestBody SensorReadingRequest request,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        readingService.record(
                                request,
                                principal.userId(),
                                principal.role(),
                                authorization
                        )
                );
    }

    @GetMapping("/sensor/{sensorId}/latest")
    public ResponseEntity<SensorReadingResponse>
    getLatest(
            @PathVariable UUID sensorId,
            @AuthenticationPrincipal SensorPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return ResponseEntity.ok(
                readingService.getLatest(
                        sensorId,
                        principal.userId(),
                        principal.role(),
                        authorization
                )
        );
    }
}