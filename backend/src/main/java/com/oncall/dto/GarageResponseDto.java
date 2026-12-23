package com.oncall.dto;

public record GarageResponseDto(
    Long id,
    String name,
    String ownerName,
    String phone,
    String address,
    double latitude,
    double longitude,
    boolean supportsBike,
    boolean supportsCar,
    boolean available,
    double rating,
    Double distanceKm
) {}
