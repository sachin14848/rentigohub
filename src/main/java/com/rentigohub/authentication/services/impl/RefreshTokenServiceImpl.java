package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.entity.RefreshTokenEntity;
import com.rentigohub.authentication.repo.RefreshTokenRepository;
import com.rentigohub.authentication.services.RefreshTokenService;
import com.rentigohub.user.entity.UserEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public void saveUserRefreshToken(UserEntity userInoEntity, String refreshToken, HttpServletRequest request) {
        var refreshTokenEntity = RefreshTokenEntity.builder()
                .domainName(request.getServerName())
                .refreshToken(refreshToken)
                .user(userInoEntity)
                .isRevoked(false)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);
    }

    @Override
    public RefreshTokenEntity getByRefreshToken(String refreshToken) {
        return refreshTokenRepository.findByRefreshTokenAndIsDeletedFalse(refreshToken).orElseThrow(()-> new ArithmeticException("Refresh token not found or has been deleted"));
    }

    @Transactional
    public void removeRefreshTokenFromDatabase(String refreshToken) {
        RefreshTokenEntity refreshTokenEntity = getByRefreshToken(refreshToken);
        refreshTokenEntity.setRevoked(true);
        refreshTokenEntity.setRefreshToken("");
        refreshTokenRepository.save(refreshTokenEntity);
    }


}
