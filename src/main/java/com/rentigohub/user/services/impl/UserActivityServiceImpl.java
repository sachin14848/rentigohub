package com.rentigohub.user.services.impl;

import com.rentigohub.user.entity.UserEntity;
import com.rentigohub.user.entity.UserLoginHistory;
import com.rentigohub.user.repo.UserLoginHistoryRepository;
import com.rentigohub.user.services.UserActivityService;
import com.rentigohub.user.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class UserActivityServiceImpl implements UserActivityService {

    private final UserLoginHistoryRepository loginHistoryRepository;
    private final UserService userService;

    @Override
    public void logLoginAttempt(String email, boolean success, String deviceId, String ipAddress, String userAgent, String location, String failureReason) {
        UserEntity user = userService.getUserByEmail(email);

        UserLoginHistory history = UserLoginHistory.builder()
                .user(user)
                .deviceId(deviceId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .location(location)
                .loginTime(LocalDateTime.now())
                .success(success)
                .failureReason(success ? null : failureReason)
                .build();

        loginHistoryRepository.save(history);
    }
}
