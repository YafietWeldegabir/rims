package com.company.rims.repo;

import com.company.rims.domain.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RolePermissionRepo extends JpaRepository<RolePermission, RolePermission.Id> {
    List<RolePermission> findById_RoleIdIn(List<UUID> roleIds);
}
