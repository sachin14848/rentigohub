package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.services.OTPService;
import com.rentigohub.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@RequiredArgsConstructor
@Service
public class OTPServiceImpl implements OTPService {

    private final RedisTemplate<String, String> otpRedisTemplate;

    @Value("${otp.expiry}")
    private int otpExpiry;

    @Override
    public void setOtpOnRedis(String email, String otp) {
        otpRedisTemplate.opsForValue().set(Constants.OTP_REDIS_KEY + email, otp, Duration.ofMinutes(otpExpiry));
    }

    @Override
    public String getOtpFromRedis(String email) {
        return otpRedisTemplate.opsForValue().get(Constants.OTP_REDIS_KEY + email);
    }
}
