package com.rentigohub.filter;

import com.rentigohub.authentication.dto.TokenType;
import com.rentigohub.authentication.services.LogoutService;
import com.rentigohub.utils.JwtTokenUtils;
import com.rentigohub.utils.ResponseUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Slf4j
public class JwtAccessTokenAuthenticationFilter extends OncePerRequestFilter {

    private final JwtDecoder accessTokenDecoder;
    private final JwtTokenUtils jwtTokenUtils;
    private final LogoutService logoutService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws IOException {
        try {
            final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith(TokenType.Bearer.name())) {
                throw new JwtException("Missing or invalid Authorization header");
            }

            final String token = authHeader.substring(7);
            if (logoutService.isTokenBlackListed(token)) {
                throw new JwtException("You Are logged out. Please log in again.");
            }
            final Jwt jwtToken = accessTokenDecoder.decode(token);
            final String userName = jwtTokenUtils.getUserName(jwtToken);
            if (!userName.isEmpty() && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = jwtTokenUtils.userDetails(userName);
                if (jwtTokenUtils.isTokenValid(jwtToken, userDetails)) {
                    UsernamePasswordAuthenticationToken createToken = new UsernamePasswordAuthenticationToken(
                            userDetails.getUsername(),
                            null,
                            userDetails.getAuthorities()
                    );
                    createToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(createToken);
                }
            }
            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            ResponseUtil.handleException(request, response, ex.getMessage(), HttpStatus.FORBIDDEN);
        }

    }


}
