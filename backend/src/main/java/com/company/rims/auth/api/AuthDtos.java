package com.company.rims.auth.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AuthDtos {

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record TokenResponse(
            String accessToken,
            String refreshToken
    ) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record StoreDto(UUID id, String code, String name) {}

    public record MeResponse(
            UUID userId,
            UUID tenantId,
            String email,
            String fullName,
            Set<String> permissions,
            List<StoreDto> stores
    ) {}
}
