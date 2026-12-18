package com.oncall.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Database entity representing an on-call mechanic working for a garage,
 * including their live GPS coordinates.
 */
@Entity
@Table(name = "mechanics")
public class Mechanic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "garage_id", nullable = false)
    private Garage garage;

    @Column(nullable = false)
    private boolean supportsBike = true;

    @Column(nullable = false)
    private boolean supportsCar = true;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false)
    private double currentLatitude;

    @Column(nullable = false)
    private double currentLongitude;

    @Column(nullable = false)
    private Instant lastLocationUpdatedAt = Instant.now();

    public Mechanic() {
    }

    public Mechanic(String name, String phone, Garage garage, boolean supportsBike, boolean supportsCar) {
        this.name = name;
        this.phone = phone;
        this.garage = garage;
        this.supportsBike = supportsBike;
        this.supportsCar = supportsCar;
        this.available = true;
        this.currentLatitude = garage.getLatitude();
        this.currentLongitude = garage.getLongitude();
        this.lastLocationUpdatedAt = Instant.now();
    }

    public void updateLocation(double latitude, double longitude) {
        this.currentLatitude = latitude;
        this.currentLongitude = longitude;
        this.lastLocationUpdatedAt = Instant.now();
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Garage getGarage() {
        return garage;
    }

    public void setGarage(Garage garage) {
        this.garage = garage;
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

    public double getCurrentLatitude() {
        return currentLatitude;
    }

    public double getCurrentLongitude() {
        return currentLongitude;
    }

    public Instant getLastLocationUpdatedAt() {
        return lastLocationUpdatedAt;
    }
}
