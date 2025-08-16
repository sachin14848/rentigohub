package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.services.JwtClaimsBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

@Component
public class DefaultJwtClaimsBuilder implements JwtClaimsBuilder {

    @Override
    public JwtClaimsSet buildAccessTokenClaims(Authentication auth, long expHours) {
        Instant now = Instant.now();
        return JwtClaimsSet.builder()
                .issuer("access-token")
                .issuedAt(now)
                .expiresAt(now.plus(expHours, ChronoUnit.HOURS))
                .subject(auth.getName())
                .claim("roles", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()))
                .build();
    }

    @Override
    public JwtClaimsSet buildRefreshTokenClaims(Authentication auth, long expDays) {
        Instant now = Instant.now();
        return JwtClaimsSet.builder()
                .issuer("refresh-token")
                .issuedAt(now)
                .expiresAt(now.plus(expDays, ChronoUnit.DAYS))
                .subject(auth.getName())
                .claim("scope", "REFRESH_TOKEN")
                .build();
    }
}
