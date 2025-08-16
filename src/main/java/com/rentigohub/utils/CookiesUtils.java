package com.rentigohub.utils;

import jakarta.servlet.http.Cookie;

public class CookiesUtils {

    private CookiesUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static String getCookieValue(Cookie[] cookies, String cookieName) {

        String  fidCookie = null;
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(cookieName)) {
                 fidCookie = cookie.getValue();
            }
        }
        return fidCookie;

    }

}
