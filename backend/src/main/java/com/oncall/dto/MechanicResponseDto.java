package com.oncall.dto;

import java.time.Instant;

public record MechanicResponseDto(
    Long id,
    String name,
    String phone,
    Long garageId,
    String garageName,
    boolean supportsBike,
    boolean supportsCar,
    boolean available,
    double currentLatitude,
    double currentLongitude,
    Instant lastLocationUpdatedAt
) {}
