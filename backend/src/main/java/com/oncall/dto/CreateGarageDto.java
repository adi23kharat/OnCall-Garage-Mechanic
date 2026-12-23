package com.oncall.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateGarageDto(
    @NotBlank(message = "Garage name is required")
    String name,

    @NotBlank(message = "Owner name is required")
    String ownerName,

    @NotBlank(message = "Phone number is required")
    String phone,

    @NotBlank(message = "Address is required")
    String address,

    @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
    Double latitude,

    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
    Double longitude,

    boolean supportsBike,
    boolean supportsCar
) {}
