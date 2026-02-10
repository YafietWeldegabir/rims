package com.company.rims.auth;

import com.company.rims.auth.jwt.JwtService;
import com.company.rims.domain.AppUser;
import com.company.rims.repo.AppUserRepo;
import com.company.rims.repo.StoreRepo;
import com.company.rims.repo.UserStoreRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepo userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    @Transactional
    public Tokens login(UUID tenantId, String email, String password) {
        AppUser user = userRepo.findByTenant_IdAndEmail(tenantId, email)
                .orElseThrow(() -> new IllegalArgumentException("invalid_credentials"));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException("user_not_active");
        }

        if (!encoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("invalid_credentials");
        }

        user.setLastLoginAt(OffsetDateTime.now());
        String access = jwtService.createAccessToken(user.getId(), user.getTenant().getId());
        String refresh = jwtService.createRefreshToken(user.getId(), user.getTenant().getId());
        return new Tokens(access, refresh);
    }

    public record Tokens(String accessToken, String refreshToken) {}
}
