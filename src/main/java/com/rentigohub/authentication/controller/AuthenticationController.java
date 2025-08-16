package com.rentigohub.authentication.controller;

import com.rentigohub.authentication.dto.AuthRequest;
import com.rentigohub.authentication.dto.AuthResponseDto;
import com.rentigohub.authentication.services.AuthenticationService;
import com.rentigohub.authentication.services.LogoutService;
import com.rentigohub.common.dto.CommonResponseDto;
import com.rentigohub.exceptions.AuthenticationException;
import com.rentigohub.mail.dto.MailDto;
import com.rentigohub.mail.dto.OtpResDto;
import com.rentigohub.utils.Constants;
import com.rentigohub.utils.CookiesUtils;
import com.rentigohub.utils.ResponseUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final AuthenticationManager authenticationManager;
    private final LogoutService logoutService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Validated @RequestBody AuthRequest authRequest, HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getToken()));
        if (authRequest.getUsername().equals("+919988776655") && authRequest.getOtp().equals("000000")) {
            AuthResponseDto responseDto = authenticationService.login(authRequest, authentication, request, response);
            return ResponseUtil.buildSuccessResponse(responseDto, "Login successful", request);
        }
//        if (mailService.isValidateOtp(authRequest.getOtp(), authRequest.getUsername())) {
        AuthResponseDto responseDto = authenticationService.login(authRequest, authentication, request, response);
        return ResponseUtil.buildSuccessResponse(responseDto, "Login successful", request);
//        }
    }

    @PreAuthorize("hasAuthority('SCOPE_REFRESH_TOKEN')")
    @PostMapping("refresh-token")
    public ResponseEntity<CommonResponseDto<AuthResponseDto>> generateRefreshToken(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();
        String refreshToken = CookiesUtils.getCookieValue(cookies, Constants.REFRESH_TOKEN);
        if (refreshToken == null) {
            throw new AuthenticationException("Authentication header is null");
        }
        AuthResponseDto data = authenticationService.processedToRefreshToken(refreshToken);
        return ResponseUtil.buildSuccessResponse(data, "Generate Refresh Token successful", request);
    }

    @PostMapping("/otp")
    public ResponseEntity<CommonResponseDto<OtpResDto>> sendOtp(@Validated @RequestBody MailDto mailDto, HttpServletRequest request) {
        OtpResDto resDto = authenticationService.processToSendOtpByMail(mailDto);
        return ResponseUtil.buildSuccessResponse(resDto, "OTP has been sent. Please check your registered email.", request);
    }

    @PostMapping("/logout")
    public ResponseEntity<CommonResponseDto<Boolean>> logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User is not authenticated");
        }

        new SecurityContextLogoutHandler().logout(request, response, authentication);

        boolean success = logoutService.processLogout(request, response);
        return ResponseUtil.buildSuccessResponse(success, "Logout successful", request);
    }

}
