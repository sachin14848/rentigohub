package com.rentigohub.authentication.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

public interface JwtClaimsBuilder {
    JwtClaimsSet buildAccessTokenClaims(Authentication auth, long expHours);
    JwtClaimsSet buildRefreshTokenClaims(Authentication auth, long expDays);
}

