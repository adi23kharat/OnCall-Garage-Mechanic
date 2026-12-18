package com.oncall.repository;

import com.oncall.model.Garage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA automatically generates SQL queries for CRUD operations on {@link Garage}.
 */
public interface GarageRepository extends JpaRepository<Garage, Long> {
    List<Garage> findByAvailableTrue();
}
