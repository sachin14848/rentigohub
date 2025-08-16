package com.rentigohub.authentication.services;

public interface OtpValidator {
    void validateOtp(String username, String otp);
}
