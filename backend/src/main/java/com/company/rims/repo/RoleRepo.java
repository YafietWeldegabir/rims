package com.company.rims.repo;

import com.company.rims.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoleRepo extends JpaRepository<Role, UUID> {
    List<Role> findByTenant_Id(UUID tenantId);
}
