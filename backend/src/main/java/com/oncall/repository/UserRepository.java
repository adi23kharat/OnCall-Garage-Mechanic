package com.oncall.repository;

import com.oncall.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.garage WHERE LOWER(u.email) = LOWER(:email)")
    Optional<User> findByEmailWithGarage(@Param("email") String email);

    boolean existsByEmailIgnoreCase(String email);
}
