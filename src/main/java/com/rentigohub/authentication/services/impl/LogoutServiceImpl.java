package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.entity.LogoutEntity;
import com.rentigohub.authentication.repo.LogoutRepository;
import com.rentigohub.authentication.services.LogoutService;
import com.rentigohub.authentication.services.RefreshTokenService;
import com.rentigohub.exceptions.AuthenticationException;
import com.rentigohub.utils.Constants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Service
public class LogoutServiceImpl implements LogoutService {

    private final LogoutRepository logoutRepository;
    private final RefreshTokenService refreshTokenService;
    private final TokenCookieManager cookieManager;

    @Override
    public void processToBlackListAccessToken(String accessToken) {
        logoutRepository.save(LogoutEntity.builder()
                .token(accessToken)
                .revoked(true)
                .build());
    }

    @Override
    public boolean isTokenBlackListed(String accessToken) {
        Optional<LogoutEntity> logoutEntity = logoutRepository.findByToken(accessToken);
        log.info("is Token is present : {}, token : {}", logoutEntity.isPresent(), accessToken);
        return logoutEntity.isPresent();
    }

    @Transactional
    public boolean processLogout(HttpServletRequest request, HttpServletResponse response) {

        String accessToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (accessToken == null) {
            throw new AuthenticationException("Authentication header is null");
        }
        processToBlackListAccessToken(accessToken.substring(7));
        String refreshToken = cookieManager.getCookiesByHttpRequest(request, Constants.REFRESH_TOKEN);
        if (refreshToken == null) {
            throw new AuthenticationException("Authentication header is null");
        }
        refreshTokenService.removeRefreshTokenFromDatabase(refreshToken);
        cookieManager.clearCookie(Constants.REFRESH_TOKEN, request, response);
        return true;
    }
}
