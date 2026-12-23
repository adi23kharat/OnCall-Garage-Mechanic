package com.oncall.controller;

import com.oncall.dto.*;
import com.oncall.model.VehicleType;
import com.oncall.service.GarageService;
import com.oncall.service.ServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints for managing garages, discovering nearby garages, and viewing garage-assigned requests.
 */
@RestController
@RequestMapping("/api/garages")
public class GarageController {

    private final GarageService garageService;
    private final ServiceRequestService requestService;

    public GarageController(GarageService garageService, ServiceRequestService requestService) {
        this.garageService = garageService;
        this.requestService = requestService;
    }

    @GetMapping
    public List<GarageResponseDto> getAllGarages() {
        return garageService.getAllGarages();
    }

    @GetMapping("/nearby")
    public List<GarageResponseDto> getNearbyGarages(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(required = false) VehicleType vehicleType,
            @RequestParam(defaultValue = "25.0") double radiusKm) {
        return garageService.findNearbyGarages(lat, lon, vehicleType, radiusKm);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GarageResponseDto createGarage(@Valid @RequestBody CreateGarageDto dto) {
        return garageService.createGarage(dto);
    }

    @PatchMapping("/{id}/location")
    public GarageResponseDto updateGarageLocation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLocationDto dto) {
        return garageService.updateGarageLocation(id, dto);
    }

    @GetMapping("/{id}/mechanics")
    public List<MechanicResponseDto> getGarageMechanics(@PathVariable Long id) {
        return garageService.getGarageMechanics(id);
    }

    @PostMapping("/{id}/mechanics")
    @ResponseStatus(HttpStatus.CREATED)
    public MechanicResponseDto addMechanic(
            @PathVariable Long id,
            @Valid @RequestBody CreateMechanicDto dto) {
        return garageService.addMechanic(id, dto);
    }

    /**
     * Garage dashboard endpoint: returns customer breakdown requests (including customer GPS location & contact info).
     */
    @GetMapping("/{id}/requests")
    public List<ServiceRequestResponseDto> getGarageRequests(@PathVariable Long id) {
        return requestService.getRequestsForGarage(id);
    }
}
