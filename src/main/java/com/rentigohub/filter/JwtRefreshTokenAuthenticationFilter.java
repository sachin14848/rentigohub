package com.rentigohub.filter;

import com.rentigohub.authentication.entity.RefreshTokenEntity;
import com.rentigohub.authentication.services.RefreshTokenService;
import com.rentigohub.utils.CookiesUtils;
import com.rentigohub.utils.JwtTokenUtils;
import com.rentigohub.utils.ResponseUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class JwtRefreshTokenAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtils jwtTokenUtils;
    private final JwtDecoder refreshTokenDecoder;
    private final RefreshTokenService refreshTokenService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            final Cookie[] cookies = request.getCookies();
            if (cookies == null) {
                throw new JwtException("Authentication headers is null");
            }

            String refreshToken = CookiesUtils.getCookieValue(cookies, "refresh_token");
            if (refreshToken == null) {
                throw new JwtException("Refresh token is required in Cookie header");
            }
            final Jwt jwtRefreshToken = refreshTokenDecoder.decode(refreshToken);

            final String userName = jwtTokenUtils.getUserName(jwtRefreshToken);
            if (!userName.isEmpty() && SecurityContextHolder.getContext().getAuthentication() == null) {
                RefreshTokenEntity refreshTokenEntity = refreshTokenService.getByRefreshToken(refreshToken);
                if (refreshTokenEntity.isRevoked()) {
                    throw new JwtException("Refresh token not found or revoked");
                }
                UserDetails userDetails = jwtTokenUtils.userDetails(userName);
                Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
                List<GrantedAuthority> updatedAuthorities = new ArrayList<>(authorities);
                updatedAuthorities.add(new SimpleGrantedAuthority("SCOPE_REFRESH_TOKEN"));
                if (jwtTokenUtils.isTokenValid(jwtRefreshToken, userDetails)) {
                    SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
                    UsernamePasswordAuthenticationToken createdToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            updatedAuthorities
                    );
                    createdToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    securityContext.setAuthentication(createdToken);
                    SecurityContextHolder.setContext(securityContext);
                }
            }
            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            ResponseUtil.handleException(request, response, ex.getMessage(), HttpStatus.UNAUTHORIZED);
        }
    }


}
