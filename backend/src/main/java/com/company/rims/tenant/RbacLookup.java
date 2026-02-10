package com.company.rims.tenant;

import com.company.rims.domain.UserRole;
import com.company.rims.repo.RoleRepo;
import com.company.rims.repo.UserRoleRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RbacLookup {
    private final UserRoleRepo userRoleRepo;
    private final RoleRepo roleRepo;

    // Simple rule for Sprint 1:
    // if user has OWNER or ADMIN role name → tenant-wide
    public boolean isTenantWideUser(UUID userId) {
        List<UserRole> urs = userRoleRepo.findById_UserId(userId);
        if (urs.isEmpty()) return false;

        Set<UUID> roleIds = urs.stream().map(r -> r.getId().getRoleId()).collect(Collectors.toSet());
        return roleRepo.findAllById(roleIds).stream()
                .anyMatch(r -> "OWNER".equalsIgnoreCase(r.getName()) || "ADMIN".equalsIgnoreCase(r.getName()));
    }
}
