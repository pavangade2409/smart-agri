package com.agri.irrigation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.agri.irrigation.dto.request.IrrigationCommandRequest;
import com.agri.irrigation.dto.response.IrrigationCommandResponse;
import com.agri.irrigation.service.IrrigationCommandService;
import com.agri.irrigation.security.IrrigationPrincipal;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/irrigation/commands")
public class IrrigationCommandController {

    private final IrrigationCommandService service;

    public IrrigationCommandController(
            IrrigationCommandService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<IrrigationCommandResponse>
    execute(
            @Valid
            @RequestBody IrrigationCommandRequest request,
            @AuthenticationPrincipal IrrigationPrincipal principal,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {

        return ResponseEntity.ok(
                service.execute(
                        request,
                        principal.userId(),
                        principal.role(),
                        authorization
                )
        );
    }
}