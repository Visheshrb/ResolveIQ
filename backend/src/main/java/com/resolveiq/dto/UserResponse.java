package com.resolveiq.dto;

import com.resolveiq.entity.Role;
import com.resolveiq.entity.User;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        Role role,
        boolean active,
        Long organizationId,
        String organizationName,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isActive(),
                user.getOrganization().getId(),
                user.getOrganization().getName(),
                user.getCreatedAt()
        );
    }
}
