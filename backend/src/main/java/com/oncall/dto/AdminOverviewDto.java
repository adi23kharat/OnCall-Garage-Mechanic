package com.oncall.dto;

import java.util.List;

/**
 * System-wide process and garage health overview for the Admin module.
 */
public record AdminOverviewDto(
        String processHealth,
        String healthSummary,
        long totalRequests,
        long pendingRequests,
        long activeRequests,
        long completedRequests,
        long cancelledRequests,
        long stalePendingRequests,
        long totalGarages,
        long availableGarages,
        long offlineGarages,
        long totalMechanics,
        long availableMechanics,
        long busyMechanics,
        List<AdminGarageHealthDto> garages,
        List<MechanicResponseDto> mechanics,
        List<ServiceRequestResponseDto> recentRequests
) {
}
