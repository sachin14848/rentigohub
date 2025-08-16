package com.rentigohub.authentication.services;

import com.rentigohub.authentication.dto.AuthRequest;
import com.rentigohub.authentication.dto.AuthResponseDto;
import com.rentigohub.mail.dto.MailDto;
import com.rentigohub.mail.dto.OtpResDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;

public interface AuthenticationService {

    AuthResponseDto login(AuthRequest authRequest, Authentication authentication, HttpServletRequest request, HttpServletResponse response);

    AuthResponseDto processedToRefreshToken(String refreshToken);

    OtpResDto processToSendOtpByMail(MailDto mailDto);

}
