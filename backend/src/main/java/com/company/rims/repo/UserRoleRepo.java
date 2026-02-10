package com.company.rims.repo;

import com.company.rims.domain.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepo extends JpaRepository<UserRole, UserRole.Id> {
    List<UserRole> findById_UserId(UUID userId);
}
