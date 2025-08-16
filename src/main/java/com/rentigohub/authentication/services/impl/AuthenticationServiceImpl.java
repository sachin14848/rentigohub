package com.rentigohub.authentication.services.impl;

import com.rentigohub.authentication.config.JwtConfigProperties;
import com.rentigohub.authentication.dto.AuthRequest;
import com.rentigohub.authentication.dto.AuthResponseDto;
import com.rentigohub.authentication.dto.TokenType;
import com.rentigohub.authentication.entity.RefreshTokenEntity;
import com.rentigohub.authentication.services.*;
import com.rentigohub.mail.dto.MailDto;
import com.rentigohub.mail.dto.OtpResDto;
import com.rentigohub.mail.services.MailService;
import com.rentigohub.user.Mapper.UserMapper;
import com.rentigohub.user.entity.UserEntity;
import com.rentigohub.user.services.UserService;
import com.rentigohub.utils.CodeGenerator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserService userService;
    private final MailService mailService;
    private final OTPService otpService;
    private final JwtService jwtService;
    private final OtpValidator otpValidator;
    private final TokenCookieManager cookieManager;
    private final JwtConfigProperties jwtConfig;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponseDto login(AuthRequest authRequest, Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        UserEntity user = userService.getUserByEmail(authRequest.getUsername());
        otpValidator.validateOtp(authRequest.getUsername(), authRequest.getOtp());
        String roles = jwtService.getRoles(authentication);
        String accessToken = jwtService.generateAccessToken(authentication);
        String refreshToken = jwtService.generateRefreshToken(authentication);
        cookieManager.addRefreshAndRoleCookies(request, response, refreshToken, roles);
        refreshTokenService.saveUserRefreshToken(user, refreshToken, request);
        return AuthResponseDto.builder()
                .accessToken(accessToken)
                .accessTokenExpiry(jwtConfig.getAccess().getTokenExp())
                .tokenType(TokenType.Bearer)
                .user(UserMapper.toDto(user))
                .build();
    }

    @Override
    public AuthResponseDto processedToRefreshToken(String refreshToken) {
        RefreshTokenEntity refreshTokenEntity = refreshTokenService.getByRefreshToken(refreshToken);
        UserEntity user = refreshTokenEntity.getUser();
        Authentication authentication = createAuthenticationObject(user);
        String accessToken = jwtService.generateAccessToken(authentication);

        return AuthResponseDto.builder()
                .accessToken(accessToken)
                .accessTokenExpiry(jwtConfig.getAccess().getTokenExp())
                .tokenType(TokenType.Bearer)
                .user(UserMapper.toDto(user))
                .build();
    }

    private static Authentication createAuthenticationObject(UserEntity userInoEntity) {
        String userName = userInoEntity.getEmail();
        String password = userInoEntity.getPassword();

        List<GrantedAuthority> authorities = userInoEntity.getRoles().stream()
                .map(Object::toString)                 // ensure it's a String
                .map(String::trim)                     // remove spaces
                .map(SimpleGrantedAuthority::new)      // wrap into GrantedAuthority
                .collect(Collectors.toList());

        return new UsernamePasswordAuthenticationToken(userName, password, authorities);
    }


    @Override
    public OtpResDto processToSendOtpByMail(MailDto mailDto) {
        String otp = CodeGenerator.generateSecureOTP();
        String email = mailDto.getEmailTo();
        String token = CodeGenerator.generateToken(email);
        userService.updateToken(email, token);
        otpService.setOtpOnRedis(email, otp);
        mailService.sendEmail(mailDto, otp);
        return OtpResDto.builder().username(email).token(token).build();
    }

}
