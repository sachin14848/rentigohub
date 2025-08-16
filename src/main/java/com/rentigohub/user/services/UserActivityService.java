package com.rentigohub.user.services;

public interface UserActivityService {

    void logLoginAttempt(String email, boolean success, String deviceId, String ipAddress, String userAgent, String location, String failureReason);

}
