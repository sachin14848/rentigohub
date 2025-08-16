package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.config.JwtConfigProperties;
import com.rentigohub.authentication.services.JwtClaimsBuilder;
import com.rentigohub.authentication.services.JwtEncoderFactory;
import com.rentigohub.authentication.services.JwtService;
import com.rentigohub.authentication.utils.TokenType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtEncoderFactory encoderFactory;
    private final JwtClaimsBuilder claimsBuilder;
    private final JwtConfigProperties jwtConfig;

    @Override
    public String generateAccessToken(Authentication authentication) {
        JwtClaimsSet claims = claimsBuilder.buildAccessTokenClaims(authentication, jwtConfig.getAccess().getTokenExp());
        return encoderFactory.getEncoder(TokenType.ACCESS)
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();
    }

    @Override
    public String generateRefreshToken(Authentication authentication) {
        JwtClaimsSet claims = claimsBuilder.buildRefreshTokenClaims(authentication, jwtConfig.getRefresh().getTokenExp());
        return encoderFactory.getEncoder(TokenType.REFRESH)
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();
    }

    @Override
    public String getRoles(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));
    }
}
