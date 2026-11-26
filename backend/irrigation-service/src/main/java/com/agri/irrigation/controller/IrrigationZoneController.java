package com.agri.irrigation.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.agri.irrigation.dto.response.IrrigationZoneResponse;
import com.agri.irrigation.security.IrrigationPrincipal;
import com.agri.irrigation.service.IrrigationZoneService;

@RestController
@RequestMapping("/api/v1/irrigation/zones")
public class IrrigationZoneController {

    private final IrrigationZoneService zoneService;

    public IrrigationZoneController(
            IrrigationZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @GetMapping
    public ResponseEntity<List<IrrigationZoneResponse>> getAll(
            @AuthenticationPrincipal IrrigationPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return ResponseEntity.ok(
                zoneService.getZones(principal.role(), authorization)
        );
    }
}
