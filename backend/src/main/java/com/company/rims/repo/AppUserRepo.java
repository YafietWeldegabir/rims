package com.company.rims.repo;

import com.company.rims.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepo extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByTenant_IdAndEmail(UUID tenantId, String email);
}
