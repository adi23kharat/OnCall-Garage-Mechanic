package com.oncall.dto;

import com.oncall.model.VehicleType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateServiceRequestDto(
    @NotBlank(message = "Customer name is required")
    String customerName,

    @NotBlank(message = "Customer phone is required")
    String customerPhone,

    @NotNull(message = "Vehicle type (BIKE or CAR) is required")
    VehicleType vehicleType,

    @NotBlank(message = "Vehicle registration number is required")
    String vehicleNumber,

    @NotBlank(message = "Issue description is required")
    String issueDescription,

    @NotNull(message = "Customer latitude is required")
    @DecimalMin("-90.0") @DecimalMax("90.0")
    Double customerLatitude,

    @NotNull(message = "Customer longitude is required")
    @DecimalMin("-180.0") @DecimalMax("180.0")
    Double customerLongitude,

    String customerAddressNote,

    // Optional: if omitted, backend picks the closest available garage automatically
    Long garageId
) {}
