package com.rentigohub.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class JwtTokenGenerator {

    @Value("${jwt.access.token.exp}")
    private long accessTokenExpirationTime;

    @Value("${jwt.refresh.token.exp}")
    private long refreshTokenExpirationTime;

    private final JwtEncoder accessTokenEncoder;
    private final JwtEncoder refreshTokenEncoder;

    public JwtTokenGenerator(
            @Qualifier("accessTokenEncoder") JwtEncoder accessTokenEncoder,
            @Qualifier("refreshTokenEncoder") JwtEncoder refreshTokenEncoder) {
        this.accessTokenEncoder = accessTokenEncoder;
        this.refreshTokenEncoder = refreshTokenEncoder;
    }

    public String generateAccessToken(Authentication authentication) {
        List<String> roles = getRolesAsList(authentication);
        Instant expireAT = Instant.now().plus(accessTokenExpirationTime, ChronoUnit.HOURS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("access-toke")
                .issuedAt(Instant.now())
                .expiresAt(expireAT)
                .subject(authentication.getName())
                .claim("roles", roles)
                .build();
        return accessTokenEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public String getRolesOfUser(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));
    }

    public static List<String> getRolesAsList(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }



    public String generateRefreshToken(Authentication authentication) {
        Instant expireAT = Instant.now().plus(refreshTokenExpirationTime, ChronoUnit.DAYS);
//        if (role.equalsIgnoreCase(Constants.ROLE_ADMIN)) {
//            expireAT = Instant.now().plus(1, ChronoUnit.DAYS);
//        }
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("refresh-token")
                .issuedAt(Instant.now())
                .expiresAt(expireAT)
                .subject(authentication.getName())
                .claim("scope", "REFRESH_TOKEN")
                .build();

        return refreshTokenEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }
}
