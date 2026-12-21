package com.oncall.config;

import com.oncall.model.Garage;
import com.oncall.model.Mechanic;
import com.oncall.model.Role;
import com.oncall.model.User;
import com.oncall.repository.GarageRepository;
import com.oncall.repository.MechanicRepository;
import com.oncall.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * Seeds sample garages, mechanics, and demo login accounts when the database is empty.
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedInitialData(
            GarageRepository garageRepository,
            MechanicRepository mechanicRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            DataSource dataSource,
            JdbcTemplate jdbcTemplate) {
        return args -> {
            // Ensure existing MySQL databases created before Role.ADMIN accept 'ADMIN' in users.role
            try (Connection conn = dataSource.getConnection()) {
                String dbName = conn.getMetaData().getDatabaseProductName();
                if (dbName != null && dbName.toLowerCase().contains("mysql")) {
                    jdbcTemplate.execute("ALTER TABLE users MODIFY COLUMN role VARCHAR(20) NOT NULL");
                }
            } catch (Exception ignored) {
                // Ignore if already migrated or not applicable
            }
            Garage firstGarage;
            if (garageRepository.count() == 0) {
                firstGarage = garageRepository.save(new Garage(
                        "Highway Pitstop & Rescue",
                        "Suresh Patil",
                        "+91-9820011223",
                        "FC Road Junction, Shivajinagar",
                        18.5246, 73.8415,
                        true, true, 4.8
                ));

                Garage quickBike = garageRepository.save(new Garage(
                        "QuickBike 24x7 Express",
                        "Amit Deshmukh",
                        "+91-9820044556",
                        "JM Road Near Balgandharva",
                        18.5196, 73.8512,
                        true, false, 4.7
                ));

                Garage cityCar = garageRepository.save(new Garage(
                        "Metro Car Care & Towing",
                        "Vikram Joshi",
                        "+91-9820077889",
                        "Koregaon Park Lane 5",
                        18.5362, 73.8939,
                        false, true, 4.6
                ));

                Garage apexAuto = garageRepository.save(new Garage(
                        "Apex Roadside Garage",
                        "Rohan Kulkarni",
                        "+91-9820099001",
                        "Kothrud Stand Main Road",
                        18.5074, 73.8077,
                        true, true, 4.9
                ));

                mechanicRepository.save(new Mechanic("Raju Pawar", "+91-9765011111", firstGarage, true, true));
                mechanicRepository.save(new Mechanic("Kiran Shinde", "+91-9765022222", firstGarage, true, false));
                mechanicRepository.save(new Mechanic("Deepak More", "+91-9765033333", quickBike, true, false));
                mechanicRepository.save(new Mechanic("Imran Shaikh", "+91-9765044444", cityCar, false, true));
                mechanicRepository.save(new Mechanic("Prakash Kale", "+91-9765055555", apexAuto, true, true));
            } else {
                firstGarage = garageRepository.findAll().getFirst();
            }

            if (userRepository.count() == 0) {
                userRepository.save(new User(
                        "Rahul Sharma",
                        "customer@oncall.com",
                        "9876543210",
                        passwordEncoder.encode("password123"),
                        Role.CUSTOMER,
                        null
                ));

                userRepository.save(new User(
                        "Suresh Patil",
                        "garage@oncall.com",
                        "9820011223",
                        passwordEncoder.encode("password123"),
                        Role.GARAGE,
                        firstGarage
                ));
            }

            if (!userRepository.existsByEmailIgnoreCase("admin@oncall.com")) {
                userRepository.save(new User(
                        "System Admin",
                        "admin@oncall.com",
                        "9000000000",
                        passwordEncoder.encode("password123"),
                        Role.ADMIN,
                        null
                ));
            }
        };
    }
}
