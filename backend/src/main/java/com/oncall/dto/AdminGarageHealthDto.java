package com.oncall.dto;

/**
 * Per-garage operational health summary for the Admin dashboard.
 */
public record AdminGarageHealthDto(
        Long id,
        String name,
        String ownerName,
        String phone,
        String address,
        boolean available,
        boolean supportsBike,
        boolean supportsCar,
        double rating,
        long totalMechanics,
        long availableMechanics,
        long pendingJobs,
        long activeJobs,
        long completedJobs,
        long cancelledJobs,
        String healthStatus
) {
}
