package com.oncall.controller;

import com.oncall.dto.MechanicResponseDto;
import com.oncall.dto.UpdateLocationDto;
import com.oncall.service.MechanicService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints for inspecting mechanics and updating a mechanic's live GPS location.
 */
@RestController
@RequestMapping("/api/mechanics")
public class MechanicController {

    private final MechanicService mechanicService;

    public MechanicController(MechanicService mechanicService) {
        this.mechanicService = mechanicService;
    }

    @GetMapping
    public List<MechanicResponseDto> getAllMechanics() {
        return mechanicService.getAllMechanics();
    }

    @GetMapping("/{id}")
    public MechanicResponseDto getMechanic(@PathVariable Long id) {
        return mechanicService.getMechanic(id);
    }

    /**
     * Called by the mechanic app as the mechanic drives toward the customer.
     */
    @PatchMapping("/{id}/location")
    public MechanicResponseDto updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLocationDto dto) {
        return mechanicService.updateLocation(id, dto);
    }
}
