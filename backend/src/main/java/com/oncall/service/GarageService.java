package com.oncall.service;

import com.oncall.dto.*;
import com.oncall.exception.ResourceNotFoundException;
import com.oncall.model.Garage;
import com.oncall.model.Mechanic;
import com.oncall.model.VehicleType;
import com.oncall.repository.GarageRepository;
import com.oncall.repository.MechanicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class GarageService {

    private final GarageRepository garageRepository;
    private final MechanicRepository mechanicRepository;

    public GarageService(GarageRepository garageRepository, MechanicRepository mechanicRepository) {
        this.garageRepository = garageRepository;
        this.mechanicRepository = mechanicRepository;
    }

    @Transactional(readOnly = true)
    public List<GarageResponseDto> getAllGarages() {
        return garageRepository.findAll().stream()
                .map(g -> toDto(g, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GarageResponseDto> findNearbyGarages(
            double customerLat, double customerLon, VehicleType vehicleType, double radiusKm) {
        return garageRepository.findByAvailableTrue().stream()
                .filter(g -> vehicleType == null || g.supports(vehicleType))
                .map(g -> {
                    double dist = DistanceUtil.haversineKm(customerLat, customerLon, g.getLatitude(), g.getLongitude());
                    return toDto(g, dist);
                })
                .filter(dto -> dto.distanceKm() <= radiusKm)
                .sorted(Comparator.comparingDouble(GarageResponseDto::distanceKm))
                .toList();
    }

    @Transactional(readOnly = true)
    public Garage getGarageEntity(Long id) {
        return garageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Garage not found with id: " + id));
    }

    @Transactional
    public GarageResponseDto createGarage(CreateGarageDto dto) {
        Garage garage = new Garage(
                dto.name(),
                dto.ownerName(),
                dto.phone(),
                dto.address(),
                dto.latitude(),
                dto.longitude(),
                dto.supportsBike(),
                dto.supportsCar(),
                4.6
        );
        return toDto(garageRepository.save(garage), null);
    }

    @Transactional
    public GarageResponseDto updateGarageLocation(Long garageId, UpdateLocationDto dto) {
        Garage garage = getGarageEntity(garageId);
        garage.setLatitude(dto.latitude());
        garage.setLongitude(dto.longitude());
        return toDto(garageRepository.save(garage), null);
    }

    @Transactional(readOnly = true)
    public List<MechanicResponseDto> getGarageMechanics(Long garageId) {
        getGarageEntity(garageId);
        return mechanicRepository.findByGarageIdWithGarage(garageId).stream()
                .map(MechanicService::toDto)
                .toList();
    }

    @Transactional
    public MechanicResponseDto addMechanic(Long garageId, CreateMechanicDto dto) {
        Garage garage = getGarageEntity(garageId);
        Mechanic mechanic = new Mechanic(
                dto.name(),
                dto.phone(),
                garage,
                dto.supportsBike(),
                dto.supportsCar()
        );
        return MechanicService.toDto(mechanicRepository.save(mechanic));
    }

    public static GarageResponseDto toDto(Garage g, Double distanceKm) {
        return new GarageResponseDto(
                g.getId(),
                g.getName(),
                g.getOwnerName(),
                g.getPhone(),
                g.getAddress(),
                g.getLatitude(),
                g.getLongitude(),
                g.isSupportsBike(),
                g.isSupportsCar(),
                g.isAvailable(),
                g.getRating(),
                distanceKm
        );
    }
}
