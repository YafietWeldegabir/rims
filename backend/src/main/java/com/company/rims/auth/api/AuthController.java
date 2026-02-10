package com.company.rims.auth.api;

import com.company.rims.auth.AuthService;
import com.company.rims.auth.UserContextService;
import com.company.rims.auth.jwt.JwtService;
import com.company.rims.domain.AppUser;
import com.company.rims.domain.UserStore;
import com.company.rims.repo.*;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

import static com.company.rims.auth.api.AuthDtos.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    // Defaults: single-tenant demo uses seeded tenant id.
    // Later: resolve tenant by domain, header, or tenant selector.
    private static final UUID DEFAULT_TENANT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final AuthService authService;
    private final JwtService jwtService;
    private final AppUserRepo userRepo;
    private final UserStoreRepo userStoreRepo;
    private final StoreRepo storeRepo;
    private final UserContextService userContext;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        var tokens = authService.login(DEFAULT_TENANT_ID, req.email(), req.password());
        return new TokenResponse(tokens.accessToken(), tokens.refreshToken());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest req) {
        Jws<Claims> jws = jwtService.parse(req.refreshToken());
        Claims c = jws.getPayload();
        if (!"refresh".equals(String.valueOf(c.get("typ")))) {
            throw new IllegalArgumentException("not_refresh_token");
        }
        UUID userId = UUID.fromString(c.getSubject());
        UUID tenantId = UUID.fromString(String.valueOf(c.get("tid")));
        String access = jwtService.createAccessToken(userId, tenantId);
        String refresh = jwtService.createRefreshToken(userId, tenantId);
        return new TokenResponse(access, refresh);
    }

    @GetMapping("/me")
    public MeResponse me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "unauthorized");
        }

        UUID userId = toUuid(auth.getPrincipal(), "principal");
        UUID tenantId = toUuid(auth.getDetails(), "details");

        AppUser u = userRepo.findById(userId).orElseThrow();

        Set<String> perms = userContext.permissionsForUser(userId);

        // Stores assigned to user
        List<UserStore> links = userStoreRepo.findAll().stream()
                .filter(us -> us.getId().getUserId().equals(userId))
                .toList();

        List<StoreDto> stores = links.stream()
                .map(us -> storeRepo.findById(us.getId().getStoreId()).orElse(null))
                .filter(Objects::nonNull)
                .filter(s -> s.getTenant().getId().equals(tenantId))
                .map(s -> new StoreDto(s.getId(), s.getCode(), s.getName()))
                .collect(Collectors.toList());

        return new MeResponse(u.getId(), tenantId, u.getEmail(), u.getFullName(), perms, stores);
    }

    private static UUID toUuid(Object value, String fieldName) {
        if (value instanceof UUID uuid) {
            return uuid;
        }
        if (value instanceof String s) {
            return UUID.fromString(s);
        }
        throw new IllegalStateException("Expected UUID/String in auth " + fieldName + " but got: " +
                (value == null ? "null" : value.getClass().getName()));
    }
}

