package com.oncall.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AcceptServiceRequestDto(
    @NotNull(message = "Mechanic ID is required")
    Long mechanicId,

    @Min(value = 1, message = "Estimated arrival must be at least 1 minute")
    Integer estimatedArrivalMinutes
) {}
