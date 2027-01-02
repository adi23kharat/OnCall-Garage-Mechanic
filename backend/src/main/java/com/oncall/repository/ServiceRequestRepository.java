package com.oncall.repository;

import com.oncall.model.RequestStatus;
import com.oncall.model.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    @Query("""
        SELECT r FROM ServiceRequest r
        JOIN FETCH r.garage
        LEFT JOIN FETCH r.mechanic
        WHERE r.id = :id
        """)
    Optional<ServiceRequest> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT r FROM ServiceRequest r
        JOIN FETCH r.garage
        LEFT JOIN FETCH r.mechanic
        WHERE r.garage.id = :garageId
        ORDER BY r.createdAt DESC
        """)
    List<ServiceRequest> findByGarageIdWithDetails(@Param("garageId") Long garageId);

    @Query("""
        SELECT r FROM ServiceRequest r
        JOIN FETCH r.garage
        LEFT JOIN FETCH r.mechanic
        WHERE r.customerPhone = :phone
        ORDER BY r.createdAt DESC
        """)
    List<ServiceRequest> findByCustomerPhoneWithDetails(@Param("phone") String phone);

    @Query("""
        SELECT r FROM ServiceRequest r
        JOIN FETCH r.garage
        LEFT JOIN FETCH r.mechanic
        WHERE (:status IS NULL OR r.status = :status)
        ORDER BY r.createdAt DESC
        """)
    List<ServiceRequest> findAllWithDetails(@Param("status") RequestStatus status);

    List<ServiceRequest> findByMechanicId(Long mechanicId);
}
