package com.rentigohub.utils;

public class Constants {
    private Constants() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    public static final String UNAUTHORIZED = "Unauthorized";
    public static final String NOT_FOUND = "Not Found";
    public static final String SUCCESS = "Success";
    public static final String CONFLICT = "Conflict";
    public static final  String PUBLIC_READ = "public-read";
    public static final String BAD_REQUEST ="Bad Request";
    public static final String INTERNAL_SERVER_ERROR ="Internal Server Error";
    public static final String USER_NOT_FOUND ="User not found";
    public static final String PAYMENT_NOT_FOUND ="Payment not found";
    public static final String ROLE_ADMIN ="ROLE_ADMIN";
    public static final String OTP_REDIS_KEY = "OTP: ";
    public static final String REFRESH_TOKEN = "refresh_token";


}
