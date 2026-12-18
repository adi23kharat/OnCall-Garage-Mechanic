package com.oncall.model;

import jakarta.persistence.*;

/**
 * Database entity representing a registered repair garage and its fixed coordinates.
 */
@Entity
@Table(name = "garages")
public class Garage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String ownerName;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private boolean supportsBike = true;

    @Column(nullable = false)
    private boolean supportsCar = true;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false)
    private double rating = 4.5;

    public Garage() {
    }

    public Garage(String name, String ownerName, String phone, String address,
                  double latitude, double longitude, boolean supportsBike, boolean supportsCar, double rating) {
        this.name = name;
        this.ownerName = ownerName;
        this.phone = phone;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.supportsBike = supportsBike;
        this.supportsCar = supportsCar;
        this.rating = rating;
        this.available = true;
    }

    public boolean supports(VehicleType vehicleType) {
        return switch (vehicleType) {
            case BIKE -> supportsBike;
            case CAR -> supportsCar;
        };
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public boolean isSupportsBike() {
        return supportsBike;
    }

    public void setSupportsBike(boolean supportsBike) {
        this.supportsBike = supportsBike;
    }

    public boolean isSupportsCar() {
        return supportsCar;
    }

    public void setSupportsCar(boolean supportsCar) {
        this.supportsCar = supportsCar;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}
