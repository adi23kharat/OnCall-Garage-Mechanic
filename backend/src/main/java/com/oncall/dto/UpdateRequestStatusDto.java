package com.oncall.dto;

import com.oncall.model.RequestStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRequestStatusDto(
    @NotNull(message = "Status is required")
    RequestStatus status
) {}
