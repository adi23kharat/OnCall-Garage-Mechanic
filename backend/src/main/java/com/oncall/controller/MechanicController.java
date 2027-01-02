package com.oncall.controller;

import com.oncall.dto.MechanicResponseDto;
import com.oncall.dto.UpdateLocationDto;
import com.oncall.service.MechanicService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mechanics")
public class MechanicController {

    private final MechanicService mechanicService;

    public MechanicController(MechanicService mechanicService) {
        this.mechanicService = mechanicService;
    }

    @PatchMapping("/{id}/location")
    public MechanicResponseDto updateLocation(@PathVariable Long id, @Valid @RequestBody UpdateLocationDto dto) {
        return mechanicService.updateLocation(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMechanic(@PathVariable Long id) {
        mechanicService.deleteMechanic(id);
    }
}
