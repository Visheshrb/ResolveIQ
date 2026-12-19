package com.resolveiq.repository;

import com.resolveiq.entity.Role;
import com.resolveiq.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findByOrganizationIdOrderByFullNameAsc(Long organizationId);
    List<User> findByOrganizationIdAndRoleInAndActiveTrueOrderByFullNameAsc(Long organizationId, List<Role> roles);
    Optional<User> findByIdAndOrganizationId(Long id, Long organizationId);
}
