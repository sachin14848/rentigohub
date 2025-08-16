package com.rentigohub.authentication.services;

public interface OTPService {

    void setOtpOnRedis(String email, String otp);

    String getOtpFromRedis(String email);

}
