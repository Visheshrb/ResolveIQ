package com.resolveiq.dto;

import com.resolveiq.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(max = 160) String fullName,
        @Email String email,
        Role role,
        Boolean active,
        @Size(min = 8, max = 72) String password
) {
}
