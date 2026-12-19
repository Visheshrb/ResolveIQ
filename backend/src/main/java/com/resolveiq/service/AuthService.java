package com.resolveiq.service;

import com.resolveiq.dto.AuthResponse;
import com.resolveiq.dto.LoginRequest;
import com.resolveiq.dto.RegisterRequest;
import com.resolveiq.dto.UserResponse;
import com.resolveiq.entity.Organization;
import com.resolveiq.entity.Role;
import com.resolveiq.entity.TicketSequence;
import com.resolveiq.entity.User;
import com.resolveiq.exception.ApiException;
import com.resolveiq.repository.OrganizationRepository;
import com.resolveiq.repository.TicketSequenceRepository;
import com.resolveiq.repository.UserRepository;
import com.resolveiq.security.AuthUser;
import com.resolveiq.security.JwtService;
import com.resolveiq.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final TicketSequenceRepository ticketSequenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            TicketSequenceRepository ticketSequenceRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.ticketSequenceRepository = ticketSequenceRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        Organization organization = new Organization();
        organization.setName(request.companyName().trim());
        organization.setSlug(uniqueSlug(request.companyName()));
        organizationRepository.save(organization);

        TicketSequence sequence = new TicketSequence();
        sequence.setOrganizationId(organization.getId());
        sequence.setNextNumber(1001);
        ticketSequenceRepository.save(sequence);

        User admin = new User();
        admin.setOrganization(organization);
        admin.setEmail(email);
        admin.setFullName(request.fullName().trim());
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        userRepository.save(admin);

        AuthUser authUser = new AuthUser(admin);
        return new AuthResponse(jwtService.generateToken(authUser), UserResponse.from(admin));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim(), request.password())
        );
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is disabled");
        }
        return new AuthResponse(jwtService.generateToken(new AuthUser(user)), UserResponse.from(user));
    }

    public UserResponse me() {
        AuthUser current = SecurityUtils.currentUser();
        User user = userRepository.findById(current.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required"));
        return UserResponse.from(user);
    }

    private String uniqueSlug(String companyName) {
        String base = companyName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        if (base.isBlank()) {
            base = "company";
        }
        String slug = base;
        int i = 2;
        while (organizationRepository.existsBySlug(slug)) {
            slug = base + "-" + i;
            i++;
        }
        return slug;
    }
}
