package com.rentigohub.authentication.services;

import com.rentigohub.authentication.entity.RefreshTokenEntity;
import com.rentigohub.user.entity.UserEntity;
import jakarta.servlet.http.HttpServletRequest;

public interface RefreshTokenService {
    void saveUserRefreshToken(UserEntity userInoEntity, String refreshToken, HttpServletRequest request);

    RefreshTokenEntity getByRefreshToken(String refreshToken);

    void removeRefreshTokenFromDatabase(String refreshToken);


}
