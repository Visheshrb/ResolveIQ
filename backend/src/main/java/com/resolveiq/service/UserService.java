package com.resolveiq.service;

import com.resolveiq.dto.CreateUserRequest;
import com.resolveiq.dto.UpdateUserRequest;
import com.resolveiq.dto.UserResponse;
import com.resolveiq.entity.Role;
import com.resolveiq.entity.User;
import com.resolveiq.exception.ApiException;
import com.resolveiq.repository.UserRepository;
import com.resolveiq.security.AuthUser;
import com.resolveiq.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> listUsers() {
        AuthUser current = requireAdmin();
        return userRepository.findByOrganizationIdOrderByFullNameAsc(current.getOrganizationId())
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    public List<UserResponse> listAgents() {
        AuthUser current = requireStaff();
        return userRepository.findByOrganizationIdAndRoleInAndActiveTrueOrderByFullNameAsc(
                        current.getOrganizationId(),
                        List.of(Role.ADMIN, Role.AGENT)
                )
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        AuthUser current = requireAdmin();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        if (request.role() == Role.ADMIN && current.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only admins can create admin accounts");
        }

        User user = new User();
        user.setOrganization(userRepository.findById(current.getId()).orElseThrow().getOrganization());
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);
        userRepository.save(user);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        AuthUser current = requireAdmin();
        User user = userRepository.findByIdAndOrganizationId(id, current.getOrganizationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        boolean editingSelf = user.getId().equals(current.getId());
        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName().trim());
        }
        if (request.email() != null && !request.email().isBlank()) {
            String email = request.email().trim().toLowerCase(Locale.ROOT);
            if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmailIgnoreCase(email)) {
                throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
            }
            user.setEmail(email);
        }
        if (request.role() != null) {
            if (editingSelf && request.role() != Role.ADMIN) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot remove your own admin role");
            }
            user.setRole(request.role());
        }
        if (request.active() != null) {
            if (editingSelf && !request.active()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot disable your own account");
            }
            user.setActive(request.active());
        }
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 8) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at least 8 characters");
            }
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return UserResponse.from(user);
    }

    private AuthUser requireAdmin() {
        AuthUser current = SecurityUtils.currentUser();
        if (current.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin access required");
        }
        return current;
    }

    private AuthUser requireStaff() {
        AuthUser current = SecurityUtils.currentUser();
        if (!current.isStaff()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Staff access required");
        }
        return current;
    }
}
