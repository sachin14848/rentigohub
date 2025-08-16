package com.rentigohub.authentication.services;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface LogoutService {

    void processToBlackListAccessToken(String accessToken);

    boolean isTokenBlackListed(String accessToken);

    boolean processLogout(HttpServletRequest request, HttpServletResponse response);

}
