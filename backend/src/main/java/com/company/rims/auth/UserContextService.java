package com.company.rims.auth;

import com.company.rims.domain.Role;
import com.company.rims.domain.RolePermission;
import com.company.rims.domain.UserRole;
import com.company.rims.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserContextService {
    private final RoleRepo roleRepo;
    private final UserRoleRepo userRoleRepo;
    private final RolePermissionRepo rolePermissionRepo;
    private final UserStoreRepo userStoreRepo;

    public Set<String> permissionsForUser(UUID userId) {
        List<UserRole> urs = userRoleRepo.findById_UserId(userId);
        List<UUID> roleIds = urs.stream().map(r -> r.getId().getRoleId()).toList();
        if (roleIds.isEmpty()) return Set.of();

        List<RolePermission> rps = rolePermissionRepo.findById_RoleIdIn(roleIds);
        return rps.stream().map(rp -> rp.getId().getPermissionCode()).collect(Collectors.toSet());
    }

    public Set<String> roleNamesForTenant(UUID tenantId) {
        return roleRepo.findByTenant_Id(tenantId).stream().map(Role::getName).collect(Collectors.toSet());
    }

    public boolean isUserAssignedToStore(UUID userId, UUID storeId) {
        return userStoreRepo.existsById_UserIdAndId_StoreId(userId, storeId);
    }
}
