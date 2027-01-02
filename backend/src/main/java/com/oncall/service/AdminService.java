package com.oncall.service;

import com.oncall.dto.AdminGarageHealthDto;
import com.oncall.dto.AdminOverviewDto;
import com.oncall.dto.GarageResponseDto;
import com.oncall.dto.MechanicResponseDto;
import com.oncall.dto.ServiceRequestResponseDto;
import com.oncall.exception.ResourceNotFoundException;
import com.oncall.model.Garage;
import com.oncall.model.Mechanic;
import com.oncall.model.RequestStatus;
import com.oncall.model.ServiceRequest;
import com.oncall.repository.GarageRepository;
import com.oncall.repository.MechanicRepository;
import com.oncall.repository.ServiceRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Aggregates system-wide process health, garage operational status, and mechanic availability for admins.
 */
@Service
public class AdminService {

    private static final long STALE_PENDING_MINUTES = 15;

    private final GarageRepository garageRepository;
    private final MechanicRepository mechanicRepository;
    private final ServiceRequestRepository requestRepository;

    public AdminService(
            GarageRepository garageRepository,
            MechanicRepository mechanicRepository,
            ServiceRequestRepository requestRepository) {
        this.garageRepository = garageRepository;
        this.mechanicRepository = mechanicRepository;
        this.requestRepository = requestRepository;
    }

    @Transactional(readOnly = true)
    public AdminOverviewDto getOverview() {
        List<Garage> garages = garageRepository.findAll();
        List<Mechanic> mechanics = mechanicRepository.findAllWithGarage();
        List<ServiceRequest> requests = requestRepository.findAllWithDetails(null);

        Instant staleCutoff = Instant.now().minus(STALE_PENDING_MINUTES, ChronoUnit.MINUTES);

        long pendingCount = 0;
        long activeCount = 0;
        long completedCount = 0;
        long cancelledCount = 0;
        long stalePendingCount = 0;

        for (ServiceRequest req : requests) {
            switch (req.getStatus()) {
                case PENDING -> {
                    pendingCount++;
                    if (req.getCreatedAt().isBefore(staleCutoff)) {
                        stalePendingCount++;
                    }
                }
                case ACCEPTED, ON_THE_WAY, ARRIVED -> activeCount++;
                case COMPLETED -> completedCount++;
                case CANCELLED -> cancelledCount++;
            }
        }

        Map<Long, List<Mechanic>> mechanicsByGarage = mechanics.stream()
                .collect(Collectors.groupingBy(m -> m.getGarage().getId()));
        Map<Long, List<ServiceRequest>> requestsByGarage = requests.stream()
                .collect(Collectors.groupingBy(r -> r.getGarage().getId()));

        List<AdminGarageHealthDto> garageHealthList = new ArrayList<>();
        long availableGarages = 0;
        for (Garage g : garages) {
            if (g.isAvailable()) {
                availableGarages++;
            }
            List<Mechanic> gMechs = mechanicsByGarage.getOrDefault(g.getId(), List.of());
            long totalM = gMechs.size();
            long availM = gMechs.stream().filter(Mechanic::isAvailable).count();

            List<ServiceRequest> gReqs = requestsByGarage.getOrDefault(g.getId(), List.of());
            long gPending = gReqs.stream().filter(r -> r.getStatus() == RequestStatus.PENDING).count();
            long gActive = gReqs.stream().filter(r ->
                    r.getStatus() == RequestStatus.ACCEPTED
                            || r.getStatus() == RequestStatus.ON_THE_WAY
                            || r.getStatus() == RequestStatus.ARRIVED).count();
            long gCompleted = gReqs.stream().filter(r -> r.getStatus() == RequestStatus.COMPLETED).count();
            long gCancelled = gReqs.stream().filter(r -> r.getStatus() == RequestStatus.CANCELLED).count();

            String healthStatus = resolveGarageHealthStatus(g.isAvailable(), totalM, availM);

            garageHealthList.add(new AdminGarageHealthDto(
                    g.getId(),
                    g.getName(),
                    g.getOwnerName(),
                    g.getPhone(),
                    g.getAddress(),
                    g.isAvailable(),
                    g.isSupportsBike(),
                    g.isSupportsCar(),
                    g.getRating(),
                    totalM,
                    availM,
                    gPending,
                    gActive,
                    gCompleted,
                    gCancelled,
                    healthStatus
            ));
        }

        long totalGarages = garages.size();
        long offlineGarages = totalGarages - availableGarages;
        long totalMechanics = mechanics.size();
        long availableMechanics = mechanics.stream().filter(Mechanic::isAvailable).count();
        long busyMechanics = totalMechanics - availableMechanics;

        ProcessAssessment assessment = assessProcessHealth(
                stalePendingCount, offlineGarages, availableGarages, totalGarages, availableMechanics);

        List<MechanicResponseDto> mechanicDtos = mechanics.stream()
                .map(MechanicService::toDto)
                .toList();

        List<ServiceRequestResponseDto> recentRequests = requests.stream()
                .limit(50)
                .map(ServiceRequestService::toDto)
                .toList();

        return new AdminOverviewDto(
                assessment.status(),
                assessment.summary(),
                requests.size(),
                pendingCount,
                activeCount,
                completedCount,
                cancelledCount,
                stalePendingCount,
                totalGarages,
                availableGarages,
                offlineGarages,
                totalMechanics,
                availableMechanics,
                busyMechanics,
                garageHealthList,
                mechanicDtos,
                recentRequests
        );
    }

    @Transactional
    public GarageResponseDto updateGarageAvailability(Long garageId, boolean available) {
        Garage garage = garageRepository.findById(garageId)
                .orElseThrow(() -> new ResourceNotFoundException("Garage not found with id: " + garageId));
        garage.setAvailable(available);
        return GarageService.toDto(garageRepository.save(garage), null);
    }

    @Transactional
    public MechanicResponseDto updateMechanicAvailability(Long mechanicId, boolean available) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + mechanicId));
        mechanic.setAvailable(available);
        return MechanicService.toDto(mechanicRepository.save(mechanic));
    }

    private String resolveGarageHealthStatus(boolean garageAvailable, long totalMechanics, long availableMechanics) {
        if (!garageAvailable) {
            return "OFFLINE";
        }
        if (totalMechanics == 0) {
            return "NO_MECHANICS";
        }
        if (availableMechanics == 0) {
            return "BUSY_ALL_MECHANICS";
        }
        return "WORKING_PROPERLY";
    }

    private ProcessAssessment assessProcessHealth(
            long stalePendingCount,
            long offlineGarages,
            long availableGarages,
            long totalGarages,
            long availableMechanics) {
        List<String> issues = new ArrayList<>();
        if (totalGarages > 0 && availableGarages == 0) {
            issues.add("All garages are currently offline");
        } else if (offlineGarages > 0) {
            issues.add(offlineGarages + " garage(s) offline");
        }
        if (stalePendingCount > 0) {
            issues.add(stalePendingCount + " pending request(s) waiting > " + STALE_PENDING_MINUTES + " min");
        }
        if (availableMechanics == 0) {
            issues.add("No mechanics currently available");
        }

        if (totalGarages > 0 && availableGarages == 0 || stalePendingCount >= 3) {
            return new ProcessAssessment("CRITICAL", String.join(" • ", issues));
        }
        if (!issues.isEmpty()) {
            return new ProcessAssessment("ATTENTION_NEEDED", String.join(" • ", issues));
        }
        return new ProcessAssessment(
                "HEALTHY",
                "All garages and service request processes are operating normally.");
    }

    private record ProcessAssessment(String status, String summary) {
    }
}
