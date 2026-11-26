package com.agri.farm.controller;

import com.agri.farm.dto.FarmRequest;
import com.agri.farm.dto.FarmResponse;
import com.agri.farm.security.FarmerPrincipal;
import com.agri.farm.service.FarmService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/farms")
public class FarmController {

    private final FarmService farmService;

    public FarmController(
            FarmService farmService) {

        this.farmService =
                farmService;
    }

    @PostMapping
    public ResponseEntity<FarmResponse>
    createFarm(
            @Valid
            @RequestBody
            FarmRequest request,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        farmService.createFarm(
                                request,
                                principal.userId()
                        )
                );
    }

    @GetMapping("/{farmId}")
    public ResponseEntity<FarmResponse>
    getFarm(
            @PathVariable Long farmId,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity.ok(
                farmService.getFarm(
                        farmId,
                        principal.userId()
                )
        );
    }

    @GetMapping("/mine")
    public ResponseEntity<List<FarmResponse>>
    getMyFarms(
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity.ok(
                farmService.getFarmsByFarmer(
                        principal.userId()
                )
        );
    }

    @PutMapping("/{farmId}")
    public ResponseEntity<FarmResponse>
    updateFarm(
            @PathVariable Long farmId,

            @Valid
            @RequestBody
            FarmRequest request,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        return ResponseEntity.ok(
                farmService.updateFarm(
                        farmId,
                        request,
                        principal.userId()
                )
        );
    }

    @DeleteMapping("/{farmId}")
    public ResponseEntity<Void>
    deleteFarm(
            @PathVariable Long farmId,
            @AuthenticationPrincipal FarmerPrincipal principal) {

        farmService.deleteFarm(
                farmId,
                principal.userId()
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}
