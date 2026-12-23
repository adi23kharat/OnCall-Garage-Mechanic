package com.oncall.dto;

import com.oncall.model.RequestStatus;
import com.oncall.model.VehicleType;
import java.time.Instant;

/**
 * Unified response shared between Customer and Garage/Mechanic views:
 * - Garage & Mechanic see customer details and customer breakdown location
 * - Customer sees garage location and the assigned mechanic's live GPS location
 */
public record ServiceRequestResponseDto(
    Long id,
    String customerName,
    String customerPhone,
    VehicleType vehicleType,
    String vehicleNumber,
    String issueDescription,
    double customerLatitude,
    double customerLongitude,
    String customerAddressNote,
    RequestStatus status,
    Integer estimatedArrivalMinutes,
    GarageSummary garage,
    MechanicSummary mechanic,
    Double mechanicDistanceKm,
    Instant createdAt,
    Instant updatedAt
) {
    public record GarageSummary(
        Long id,
        String name,
        String phone,
        String address,
        double latitude,
        double longitude,
        double distanceFromCustomerKm
    ) {}

    public record MechanicSummary(
        Long id,
        String name,
        String phone,
        double currentLatitude,
        double currentLongitude,
        Instant lastLocationUpdatedAt
    ) {}
}
