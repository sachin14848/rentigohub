package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.services.OTPService;
import com.rentigohub.authentication.services.OtpValidator;
import com.rentigohub.exceptions.AuthenticationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpValidatorImpl implements OtpValidator {

    private final OTPService otpService;

    @Override
    public void validateOtp(String username, String otp) {
        String redisOtp = otpService.getOtpFromRedis(username);
        if (redisOtp == null) {
            throw new AuthenticationException("OTP expired or not generated for user: " + username);
        }
        if (!otp.equals(redisOtp)) {
            throw new AuthenticationException("Incorrect OTP.");
        }
    }
}

