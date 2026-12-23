package com.oncall.service;

import com.oncall.dto.MechanicResponseDto;
import com.oncall.dto.UpdateLocationDto;
import com.oncall.exception.ResourceNotFoundException;
import com.oncall.model.Mechanic;
import com.oncall.repository.MechanicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MechanicService {

    private final MechanicRepository mechanicRepository;

    public MechanicService(MechanicRepository mechanicRepository) {
        this.mechanicRepository = mechanicRepository;
    }

    @Transactional(readOnly = true)
    public List<MechanicResponseDto> getAllMechanics() {
        return mechanicRepository.findAllWithGarage().stream()
                .map(MechanicService::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public MechanicResponseDto getMechanic(Long id) {
        Mechanic mechanic = getMechanicEntity(id);
        return toDto(mechanic);
    }

    @Transactional
    public MechanicResponseDto updateLocation(Long id, UpdateLocationDto dto) {
        Mechanic mechanic = getMechanicEntity(id);
        mechanic.updateLocation(dto.latitude(), dto.longitude());
        return toDto(mechanicRepository.save(mechanic));
    }

    @Transactional(readOnly = true)
    public Mechanic getMechanicEntity(Long id) {
        return mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + id));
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
