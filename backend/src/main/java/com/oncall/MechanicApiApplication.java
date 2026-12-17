package com.oncall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the OnCall Garage Mechanic Spring Boot backend.
 * Scans all sub-packages under {@code com.oncall} for controllers, services, and repositories.
 */
@SpringBootApplication
public class MechanicApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MechanicApiApplication.class, args);
    }
}
