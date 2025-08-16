package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.services.JwtEncoderFactory;
import com.rentigohub.authentication.utils.TokenType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.stereotype.Component;

@Component
public class JwtEncoderFactoryImpl implements JwtEncoderFactory {

    private final JwtEncoder accessTokenEncoder;
    private final JwtEncoder refreshTokenEncoder;

    public JwtEncoderFactoryImpl(
            @Qualifier("accessTokenEncoder") JwtEncoder accessTokenEncoder,
            @Qualifier("refreshTokenEncoder") JwtEncoder refreshTokenEncoder) {
        this.accessTokenEncoder = accessTokenEncoder;
        this.refreshTokenEncoder = refreshTokenEncoder;
    }

    @Override
    public JwtEncoder getEncoder(TokenType type) {
        return (type == TokenType.ACCESS) ? accessTokenEncoder : refreshTokenEncoder;
    }
}
