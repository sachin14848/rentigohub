package com.rentigohub.authentication.config;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.rentigohub.authentication.repord.RSAAccessTokenRecord;
import com.rentigohub.authentication.repord.RefreshTokenRecord;
import com.rentigohub.authentication.services.LogoutService;
import com.rentigohub.authentication.services.RefreshTokenService;
import com.rentigohub.exceptions.CustomAccessDeniedHandler;
import com.rentigohub.exceptions.CustomJwtAuthenticationEntryPoint;
import com.rentigohub.filter.JwtAccessTokenAuthenticationFilter;
import com.rentigohub.filter.JwtRefreshTokenAuthenticationFilter;
import com.rentigohub.utils.JwtTokenUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity
@Configuration
public class AuthenticationConfiguration {

    private final UserAuthenticationProvider userAuthenticationProvider;
    private final RefreshTokenRecord refreshTokenRecord;
    private final RSAAccessTokenRecord rsaAccessTokenRecord;
    private final JwtTokenUtils jwtTokenUtils;
    private final RefreshTokenService refreshTokenService;
    private final LogoutService logoutService;

    @Bean
    @Order(1)
    public SecurityFilterChain processToAuthenticateLogin(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .securityMatcher("/v1/auth/login")
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationManager(authenticationManager(httpSecurity))
                .build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain processToFilterAuthentication(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .securityMatcher("/api/**", "/swagger-u/**")
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(req -> req.anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(http -> http
                                .decoder(accessTokenDecoder())
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())
                        ))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new JwtAccessTokenAuthenticationFilter(accessTokenDecoder(), jwtTokenUtils, logoutService), UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> {
                    ex.authenticationEntryPoint(authenticationEntryPoint());
                    ex.accessDeniedHandler(accessDeniedHandler());
                })
                .httpBasic(withDefaults())
                .headers(headers -> headers
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000)  // 1 year
                        )
                )
                .build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain processToFilterRefreshToken(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .securityMatcher("/auth/refresh-token")
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(req -> req.anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwtConfigurer -> jwtConfigurer.decoder(refreshTokenDecoder())))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new JwtRefreshTokenAuthenticationFilter(jwtTokenUtils, refreshTokenDecoder(), refreshTokenService), UsernamePasswordAuthenticationFilter.class)
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    @Order(4)
    public SecurityFilterChain processToLogout(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .securityMatcher("/auth/logout")
                .authorizeHttpRequests(req -> req.anyRequest().authenticated())
                .addFilterBefore(new JwtAccessTokenAuthenticationFilter(accessTokenDecoder(), jwtTokenUtils, logoutService), UsernamePasswordAuthenticationFilter.class)
                .httpBasic(withDefaults())
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(userAuthenticationProvider)
                .build();
    }

    @Bean(name = "accessTokenEncoder")
    public JwtEncoder accessTokeEncoder() {
        JWK jwk = new RSAKey.Builder(rsaAccessTokenRecord.rsaPublicKey()).privateKey(rsaAccessTokenRecord.rsaPrivateKey()).build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean(name = "refreshTokenEncoder")
    public JwtEncoder refreshTokenEncoder() {
        JWK jwk = new RSAKey.Builder(refreshTokenRecord.rsaPublicKey()).privateKey(refreshTokenRecord.rsaPrivateKey()).build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean(name = "accessTokenDecoder")
    public JwtDecoder accessTokenDecoder() {
        return NimbusJwtDecoder.withPublicKey(rsaAccessTokenRecord.rsaPublicKey()).build();
    }

    @Bean(name = "refreshTokenDecoder")
    public JwtDecoder refreshTokenDecoder() {
        return NimbusJwtDecoder.withPublicKey(refreshTokenRecord.rsaPublicKey()).build();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new CustomJwtAuthenticationEntryPoint(); // or your custom entry point
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return new CustomAccessDeniedHandler();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles"); // 🔁 custom claim
        grantedAuthoritiesConverter.setAuthorityPrefix(""); // or "ROLE_" if your roles don’t already have it

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return converter;
    }


}
