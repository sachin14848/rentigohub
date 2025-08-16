package com.rentigohub.authentication.services;

import com.rentigohub.authentication.utils.TokenType;
import org.springframework.security.oauth2.jwt.JwtEncoder;

public interface JwtEncoderFactory {
    JwtEncoder getEncoder(TokenType type);
}
