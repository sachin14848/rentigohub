package com.rentigohub.authentication.services;

import org.springframework.security.core.Authentication;

public interface JwtService {
    String getRoles(Authentication auth);
    String generateAccessToken(Authentication auth);
    String generateRefreshToken(Authentication auth);
}
