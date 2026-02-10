package com.company.rims.tenant;

import com.company.rims.common.context.TenantStoreContext;
import com.company.rims.repo.StoreRepo;
import com.company.rims.repo.UserRoleRepo;
import com.company.rims.repo.UserStoreRepo;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;
import java.util.regex.*;

@Component
@RequiredArgsConstructor
public class TenantStoreScopingFilter extends OncePerRequestFilter {

    private static final Pattern STORE_PATH = Pattern.compile("^/api/v1/stores/([0-9a-fA-F\\-]{36})(/.*)?$");

    private final StoreRepo storeRepo;
    private final UserStoreRepo userStoreRepo;
    private final UserRoleRepo userRoleRepo;
    private final RbacLookup rbacLookup;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String p = request.getRequestURI();
        return p.startsWith("/api/v1/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            chain.doFilter(req, res);
            return;
        }

        UUID userId = (UUID) auth.getPrincipal();
        UUID tenantId = (UUID) auth.getDetails();

        String path = req.getRequestURI();
        Matcher m = STORE_PATH.matcher(path);

        // Only enforce store rules on /stores/{storeId}/...
        if (!m.find()) {
            TenantStoreContext.set(tenantId, null);
            try { chain.doFilter(req, res); } finally { TenantStoreContext.clear(); }
            return;
        }

        UUID storeId;
        try {
            storeId = UUID.fromString(m.group(1));
        } catch (Exception e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\":\"invalid_store_id\"}");
            return;
        }

        // store must belong to tenant
        if (storeRepo.findByIdAndTenant_Id(storeId, tenantId).isEmpty()) {
            res.setStatus(403);
            res.getWriter().write("{\"error\":\"store_not_in_tenant\"}");
            return;
        }

        // If tenant-wide role (OWNER/ADMIN) allow; else must be assigned to store
        boolean tenantWide = rbacLookup.isTenantWideUser(userId);
        if (!tenantWide && !userStoreRepo.existsById_UserIdAndId_StoreId(userId, storeId)) {
            res.setStatus(403);
            res.getWriter().write("{\"error\":\"user_not_assigned_to_store\"}");
            return;
        }

        TenantStoreContext.set(tenantId, storeId);
        try { chain.doFilter(req, res); } finally { TenantStoreContext.clear(); }
    }
}
