package com.oncall.dto;

import com.oncall.model.Role;

public record AuthResponseDto(
    String token,
    Long userId,
    String fullName,
    String email,
    String phone,
    Role role,
    Long garageId
) {}
