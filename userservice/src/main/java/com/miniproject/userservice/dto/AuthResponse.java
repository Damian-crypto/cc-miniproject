package com.miniproject.userservice.dto;

import com.miniproject.userservice.model.Role;

public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String username,
        String email,
        Role role
) {
    public static AuthResponse bearer(String token, Long userId, String username, String email, Role role) {
        return new AuthResponse(token, "Bearer", userId, username, email, role);
    }
}
