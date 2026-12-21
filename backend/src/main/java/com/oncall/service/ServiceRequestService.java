package com.oncall.service;

import com.oncall.dto.AcceptServiceRequestDto;
import com.oncall.dto.CreateServiceRequestDto;
import com.oncall.dto.ServiceRequestResponseDto;
import com.oncall.exception.BadRequestException;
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

import java.util.Comparator;
import java.util.List;

@Service
public class ServiceRequestService {

    private final ServiceRequestRepository requestRepository;
    private final GarageRepository garageRepository;
    private final MechanicRepository mechanicRepository;

    public ServiceRequestService(
            ServiceRequestRepository requestRepository,
            GarageRepository garageRepository,
            MechanicRepository mechanicRepository) {
        this.requestRepository = requestRepository;
        this.garageRepository = garageRepository;
        this.mechanicRepository = mechanicRepository;
    }

    @Transactional
    public ServiceRequestResponseDto createRequest(CreateServiceRequestDto dto) {
        Garage selectedGarage = resolveTargetGarage(dto);

        if (!selectedGarage.supports(dto.vehicleType())) {
            throw new BadRequestException(
                    selectedGarage.getName() + " does not service " + dto.vehicleType() + " vehicles");
        }

        ServiceRequest request = new ServiceRequest();
        request.setCustomerName(dto.customerName());
        request.setCustomerPhone(dto.customerPhone());
        request.setVehicleType(dto.vehicleType());
        request.setVehicleNumber(dto.vehicleNumber().toUpperCase());
        request.setIssueDescription(dto.issueDescription());
        request.setCustomerLatitude(dto.customerLatitude());
        request.setCustomerLongitude(dto.customerLongitude());
        request.setCustomerAddressNote(dto.customerAddressNote());
        request.setGarage(selectedGarage);
        request.setStatus(RequestStatus.PENDING);

        ServiceRequest saved = requestRepository.save(request);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public ServiceRequestResponseDto getRequest(Long id) {
        ServiceRequest req = requestRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + id));
        return toDto(req);
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestResponseDto> getRequests(String customerPhone, RequestStatus status) {
        List<ServiceRequest> list = (customerPhone != null && !customerPhone.isBlank())
                ? requestRepository.findByCustomerPhoneWithDetails(customerPhone.trim())
                : requestRepository.findAllWithDetails(status);
        return list.stream().map(ServiceRequestService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ServiceRequestResponseDto> getRequestsForGarage(Long garageId) {
        if (!garageRepository.existsById(garageId)) {
            throw new ResourceNotFoundException("Garage not found with id: " + garageId);
        }
        return requestRepository.findByGarageIdWithDetails(garageId).stream()
                .map(ServiceRequestService::toDto)
                .toList();
    }

    @Transactional
    public ServiceRequestResponseDto acceptRequest(Long requestId, AcceptServiceRequestDto dto) {
        ServiceRequest request = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Only PENDING requests can be accepted (current: " + request.getStatus() + ")");
        }

        Mechanic mechanic = mechanicRepository.findById(dto.mechanicId())
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + dto.mechanicId()));

        if (!mechanic.getGarage().getId().equals(request.getGarage().getId())) {
            throw new BadRequestException("Selected mechanic does not belong to " + request.getGarage().getName());
        }

        request.setMechanic(mechanic);
        request.setStatus(RequestStatus.ACCEPTED);

        int eta = dto.estimatedArrivalMinutes() != null
                ? dto.estimatedArrivalMinutes()
                : estimateMinutes(
                        mechanic.getCurrentLatitude(),
                        mechanic.getCurrentLongitude(),
                        request.getCustomerLatitude(),
                        request.getCustomerLongitude());
        request.setEstimatedArrivalMinutes(eta);

        mechanic.setAvailable(false);
        mechanicRepository.save(mechanic);

        return toDto(requestRepository.save(request));
    }

    @Transactional
    public ServiceRequestResponseDto updateStatus(Long requestId, RequestStatus newStatus) {
        ServiceRequest request = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found with id: " + requestId));

        validateTransition(request.getStatus(), newStatus);
        request.setStatus(newStatus);

        if ((newStatus == RequestStatus.COMPLETED || newStatus == RequestStatus.CANCELLED)
                && request.getMechanic() != null) {
            Mechanic mechanic = request.getMechanic();
            mechanic.setAvailable(true);
            mechanicRepository.save(mechanic);
        }

        return toDto(requestRepository.save(request));
    }

    private Garage resolveTargetGarage(CreateServiceRequestDto dto) {
        if (dto.garageId() != null) {
            return garageRepository.findById(dto.garageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Garage not found with id: " + dto.garageId()));
        }

        return garageRepository.findByAvailableTrue().stream()
                .filter(g -> g.supports(dto.vehicleType()))
                .min(Comparator.comparingDouble(g ->
                        DistanceUtil.haversineKm(dto.customerLatitude(), dto.customerLongitude(), g.getLatitude(), g.getLongitude())))
                .orElseThrow(() -> new BadRequestException("No available garage supports " + dto.vehicleType()));
    }

    private void validateTransition(RequestStatus current, RequestStatus next) {
        if (current == RequestStatus.COMPLETED || current == RequestStatus.CANCELLED) {
            throw new BadRequestException("Cannot change status of a " + current + " request");
        }
        if (current == RequestStatus.PENDING && next != RequestStatus.CANCELLED && next != RequestStatus.ACCEPTED) {
            throw new BadRequestException("PENDING request must be ACCEPTED by a garage first");
        }
    }

    private int estimateMinutes(double lat1, double lon1, double lat2, double lon2) {
        double km = DistanceUtil.haversineKm(lat1, lon1, lat2, lon2);
        // Rough urban roadside speed ~25 km/h plus 3 min dispatch prep
        return Math.max(5, (int) Math.round((km / 25.0) * 60.0) + 3);
    }

    public static ServiceRequestResponseDto toDto(ServiceRequest r) {
        Garage g = r.getGarage();
        double garageDist = DistanceUtil.haversineKm(
                r.getCustomerLatitude(), r.getCustomerLongitude(), g.getLatitude(), g.getLongitude());

        ServiceRequestResponseDto.GarageSummary garageSummary = new ServiceRequestResponseDto.GarageSummary(
                g.getId(),
                g.getName(),
                g.getPhone(),
                g.getAddress(),
                g.getLatitude(),
                g.getLongitude(),
                garageDist
        );

        Mechanic m = r.getMechanic();
        ServiceRequestResponseDto.MechanicSummary mechanicSummary = null;
        Double mechanicDistanceKm = null;
        if (m != null) {
            mechanicSummary = new ServiceRequestResponseDto.MechanicSummary(
                    m.getId(),
                    m.getName(),
                    m.getPhone(),
                    m.getCurrentLatitude(),
                    m.getCurrentLongitude(),
                    m.getLastLocationUpdatedAt()
            );
            mechanicDistanceKm = DistanceUtil.haversineKm(
                    r.getCustomerLatitude(), r.getCustomerLongitude(),
                    m.getCurrentLatitude(), m.getCurrentLongitude());
        }

        return new ServiceRequestResponseDto(
                r.getId(),
                r.getCustomerName(),
                r.getCustomerPhone(),
                r.getVehicleType(),
                r.getVehicleNumber(),
                r.getIssueDescription(),
                r.getCustomerLatitude(),
                r.getCustomerLongitude(),
                r.getCustomerAddressNote(),
                r.getStatus(),
                r.getEstimatedArrivalMinutes(),
                garageSummary,
                mechanicSummary,
                mechanicDistanceKm,
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}
