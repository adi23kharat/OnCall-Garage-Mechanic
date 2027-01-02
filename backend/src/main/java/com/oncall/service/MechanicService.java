package com.oncall.service;

import com.oncall.dto.MechanicResponseDto;
import com.oncall.dto.UpdateLocationDto;
import com.oncall.exception.ResourceNotFoundException;
import com.oncall.model.Mechanic;
import com.oncall.model.RequestStatus;
import com.oncall.model.ServiceRequest;
import com.oncall.repository.MechanicRepository;
import com.oncall.repository.ServiceRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MechanicService {

    private final MechanicRepository mechanicRepository;
    private final ServiceRequestRepository requestRepository;

    public MechanicService(MechanicRepository mechanicRepository, ServiceRequestRepository requestRepository) {
        this.mechanicRepository = mechanicRepository;
        this.requestRepository = requestRepository;
    }

    @Transactional
    public MechanicResponseDto updateLocation(Long mechanicId, UpdateLocationDto dto) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + mechanicId));
        mechanic.updateLocation(dto.latitude(), dto.longitude());
        return toDto(mechanicRepository.save(mechanic));
    }

    @Transactional
    public void deleteMechanic(Long mechanicId) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + mechanicId));

        List<ServiceRequest> assignedRequests = requestRepository.findByMechanicId(mechanicId);
        for (ServiceRequest req : assignedRequests) {
            req.setMechanic(null);
            if (req.getStatus() == RequestStatus.ACCEPTED
                    || req.getStatus() == RequestStatus.ON_THE_WAY
                    || req.getStatus() == RequestStatus.ARRIVED) {
                req.setStatus(RequestStatus.PENDING);
                req.setEstimatedArrivalMinutes(null);
            }
        }
        if (!assignedRequests.isEmpty()) {
            requestRepository.saveAll(assignedRequests);
        }

        mechanicRepository.delete(mechanic);
    }

    public static MechanicResponseDto toDto(Mechanic m) {
        return new MechanicResponseDto(
                m.getId(),
                m.getName(),
                m.getPhone(),
                m.getGarage().getId(),
                m.getGarage().getName(),
                m.isSupportsBike(),
                m.isSupportsCar(),
                m.isAvailable(),
                m.getCurrentLatitude(),
                m.getCurrentLongitude(),
                m.getLastLocationUpdatedAt()
        );
    }
}
