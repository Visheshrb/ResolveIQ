package com.resolveiq.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
