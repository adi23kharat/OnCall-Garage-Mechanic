package com.oncall.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateMechanicDto(
    @NotBlank(message = "Mechanic name is required")
    String name,

    @NotBlank(message = "Mechanic phone is required")
    String phone,

    boolean supportsBike,
    boolean supportsCar
) {}
