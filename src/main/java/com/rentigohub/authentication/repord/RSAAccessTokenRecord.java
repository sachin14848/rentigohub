package com.rentigohub.authentication.repord;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@ConfigurationProperties(prefix = "jwt.refresh")
public record RSAAccessTokenRecord(RSAPublicKey rsaPublicKey, RSAPrivateKey rsaPrivateKey) {
}
