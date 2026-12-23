package com.oncall.service;

import com.oncall.dto.AuthResponseDto;
import com.oncall.dto.LoginRequestDto;
import com.oncall.dto.RegisterRequestDto;
import com.oncall.exception.BadRequestException;
import com.oncall.exception.ResourceNotFoundException;
import com.oncall.model.Garage;
import com.oncall.model.Mechanic;
import com.oncall.model.Role;
import com.oncall.model.User;
import com.oncall.repository.GarageRepository;
import com.oncall.repository.MechanicRepository;
import com.oncall.repository.UserRepository;
import com.oncall.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final GarageRepository garageRepository;
    private final MechanicRepository mechanicRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(
            UserRepository userRepository,
            GarageRepository garageRepository,
            MechanicRepository mechanicRepository,
            PasswordEncoder passwordEncoder,
            TokenService tokenService) {
        this.userRepository = userRepository;
        this.garageRepository = garageRepository;
        this.mechanicRepository = mechanicRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public AuthResponseDto register(RegisterRequestDto dto) {
        if (userRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new BadRequestException("An account with this email already exists");
        }

        Garage garage = null;
        if (dto.role() == Role.GARAGE && dto.garageName() != null && !dto.garageName().isBlank()) {
            double lat = dto.garageLatitude() != null ? dto.garageLatitude() : 18.5215;
            double lon = dto.garageLongitude() != null ? dto.garageLongitude() : 73.8465;
            String address = (dto.garageAddress() != null && !dto.garageAddress().isBlank())
                    ? dto.garageAddress()
                    : "Main Road";
            boolean bike = dto.supportsBike() == null || dto.supportsBike();
            boolean car = dto.supportsCar() == null || dto.supportsCar();

            garage = garageRepository.save(new Garage(
                    dto.garageName().trim(),
                    dto.fullName().trim(),
                    dto.phone().trim(),
                    address.trim(),
                    lat,
                    lon,
                    bike,
                    car,
                    4.6
            ));
            // Also register the owner as the initial on-call mechanic for that garage
            mechanicRepository.save(new Mechanic(dto.fullName().trim(), dto.phone().trim(), garage, bike, car));
        }

        User user = new User(
                dto.fullName().trim(),
                dto.email(),
                dto.phone().trim(),
                passwordEncoder.encode(dto.password()),
                dto.role(),
                garage
        );

        User saved = userRepository.save(user);
        String token = tokenService.generateToken(saved);
        return toAuthResponse(saved, token);
    }

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto dto) {
        User user = userRepository.findByEmailWithGarage(dto.email().trim())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(dto.password(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }

        String token = tokenService.generateToken(user);
        return toAuthResponse(user, token);
    }

    @Transactional(readOnly = true)
    public AuthResponseDto getCurrentUser(String email) {
        User user = userRepository.findByEmailWithGarage(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toAuthResponse(user, null);
    }

    private AuthResponseDto toAuthResponse(User user, String token) {
        Long garageId = user.getGarage() != null ? user.getGarage().getId() : null;
        return new AuthResponseDto(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                garageId
        );
    }
}
