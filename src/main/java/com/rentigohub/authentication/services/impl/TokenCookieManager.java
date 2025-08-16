package com.rentigohub.authentication.services.impl;

import com.rentigohub.utils.Constants;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TokenCookieManager {

    @Value("${jwt.refresh.token.exp}")
    private long refreshTokenExpirationTime;

    public void addRefreshAndRoleCookies(HttpServletRequest request,
                                         HttpServletResponse response,
                                         String refreshToken,
                                         String role) {
        String domain = determineDomain(request.getServerName());
        int expiry = (int) refreshTokenExpirationTime * 24 * 60 * 60;

        Cookie refreshTokenCookie = createCookie(Constants.REFRESH_TOKEN, refreshToken, domain, expiry);
        Cookie roleCookie = createCookie("role", role, domain, expiry);

        response.addCookie(refreshTokenCookie);
        response.addCookie(roleCookie);

        // Manually set SameSite=None
        response.addHeader("Set-Cookie", String.format(
                "refresh_token=%s; Path=/; Domain=%s; Max-Age=%d; HttpOnly; Secure; SameSite=None",
                refreshToken, domain, expiry));
        response.addHeader("Set-Cookie", String.format(
                "role=%s; Path=/; Domain=%s; Max-Age=%d; HttpOnly; Secure; SameSite=None",
                role, domain, expiry));
    }

    public void clearCookie(String cookieName, HttpServletRequest request, HttpServletResponse response) {
        Cookie cookie = new Cookie(cookieName, null);
        cookie.setPath("/auth"); // Ensure this matches the path where the cookie was set
        cookie.setHttpOnly(true); // Ensure HttpOnly is set (as when the cookie was created)
        cookie.setMaxAge(0); // Max age 0 deletes the cookie
        cookie.setSecure(true); // Ensure Secure is set if it was set when creating the cookie
        cookie.setDomain(request.getServerName()); // Set the correct domain
        response.addCookie(cookie); // Add cookie to the response
    }

    public String getCookiesByHttpRequest(HttpServletRequest request, String cookieName){
        Cookie[] cookies = request.getCookies();
        String refreshToken = null;
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(cookieName)) {
                refreshToken = cookie.getValue();
            }
        }
        return refreshToken;
    }

    private String determineDomain(String requestDomain) {
        return requestDomain.equals("localhost") ? "localhost" : "pro11.live";
    }

    private Cookie createCookie(String name, String value, String domain, int expiry) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setDomain(domain);
        cookie.setMaxAge(expiry);
        return cookie;
    }

}
