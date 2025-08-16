package com.rentigohub.authentication.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfigProperties {
    private TokenConfig access;
    private TokenConfig refresh;

    @Data
    public static class TokenConfig {
        private long tokenExp;
    }
}
