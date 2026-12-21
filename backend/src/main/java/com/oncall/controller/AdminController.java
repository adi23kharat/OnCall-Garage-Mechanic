package com.oncall.controller;

import com.oncall.dto.AdminOverviewDto;
import com.oncall.dto.AvailabilityUpdateDto;
import com.oncall.dto.GarageResponseDto;
import com.oncall.dto.MechanicResponseDto;
import com.oncall.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for the Admin module to monitor process health and manage garage/mechanic availability.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public AdminOverviewDto getOverview() {
        return adminService.getOverview();
    }

    @PatchMapping("/garages/{id}/availability")
    public GarageResponseDto updateGarageAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityUpdateDto dto) {
        return adminService.updateGarageAvailability(id, dto.available());
    }

    @PatchMapping("/mechanics/{id}/availability")
    public MechanicResponseDto updateMechanicAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityUpdateDto dto) {
        return adminService.updateMechanicAvailability(id, dto.available());
    }
}
