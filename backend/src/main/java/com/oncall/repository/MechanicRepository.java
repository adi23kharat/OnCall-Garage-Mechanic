package com.oncall.repository;

import com.oncall.model.Mechanic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MechanicRepository extends JpaRepository<Mechanic, Long> {

    @Query("SELECT m FROM Mechanic m JOIN FETCH m.garage WHERE m.garage.id = :garageId")
    List<Mechanic> findByGarageIdWithGarage(@Param("garageId") Long garageId);

    @Query("SELECT m FROM Mechanic m JOIN FETCH m.garage")
    List<Mechanic> findAllWithGarage();
}
