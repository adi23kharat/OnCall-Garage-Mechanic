package com.oncall.dto;

import com.oncall.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
    @NotBlank(message = "Full name is required")
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email")
    String email,

    @NotBlank(message = "Phone number is required")
    String phone,

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    String password,

    @NotNull(message = "Role (CUSTOMER or GARAGE) is required")
    Role role,

    // Optional garage setup fields when registering as Role.GARAGE
    String garageName,
    String garageAddress,
    Double garageLatitude,
    Double garageLongitude,
    Boolean supportsBike,
    Boolean supportsCar
) {}
