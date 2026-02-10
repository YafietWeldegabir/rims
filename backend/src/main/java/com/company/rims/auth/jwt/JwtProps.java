package com.company.rims.auth.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix="app.jwt")
public record JwtProps(
        String issuer,
        int accessTokenMinutes,
        int refreshTokenDays,
        String secret
) {}
