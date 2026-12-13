package com.miniproject.userservice.dto;

import com.miniproject.userservice.model.Role;

public record TokenValidationResponse(
        Long userId,
        Role role
) {
}
