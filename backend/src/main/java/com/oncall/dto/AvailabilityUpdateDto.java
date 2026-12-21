package com.oncall.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request body for toggling garage or mechanic availability by Admin.
 */
public record AvailabilityUpdateDto(
        @NotNull(message = "available flag is required")
        Boolean available
) {
}
