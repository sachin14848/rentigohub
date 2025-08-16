package com.rentigohub.registration.services.impl;

import com.rentigohub.mail.dto.MailDto;
import com.rentigohub.mail.services.MailService;
import com.rentigohub.registration.dto.TempUserDto;
import com.rentigohub.registration.dto.TempUserResponseDto;
import com.rentigohub.registration.entity.TempUser;
import com.rentigohub.registration.repo.TempUserRepository;
import com.rentigohub.registration.services.RegistrationService;
import com.rentigohub.user.services.UserService;
import com.rentigohub.utils.CodeGenerator;
import com.rentigohub.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final TempUserRepository tempUserRepository;
    private final UserService userService;
    private final MailService mailService;

    @Override
    public TempUserResponseDto createUser(TempUserDto tempUserDto) {
        validateOtpRequest(tempUserDto);
        userService.validateRegistrationInput(tempUserDto);
        String otp = CodeGenerator.generateSecureOTP();
        String token = CodeGenerator.generateToken(tempUserDto.getUsername() + tempUserDto.getPhone());
        mailService.sendEmail(MailDto.builder().emailTo(tempUserDto.getEmail()).build(), otp);
        TempUser tempUser = tempUserRepository.save(TempUser.builder()
                .username(tempUserDto.getUsername())
                .email(tempUserDto.getEmail())
                .phone(tempUserDto.getPhone())
                .acceptedTermsAndConditions(tempUserDto.getAcceptedTermsAndConditions())
                .referralCode(tempUserDto.getReferralCode())
                .otp(otp)
                .token(token)
                .expiryDate(new Date())
                .otpCreatedAt(new Date())
                .roles(tempUserDto.getRoles())
                .build());
        return tempUserMappedToResponse(tempUser);
    }

    @Override
    public void verifyUserRegistration(TempUserDto registrationDto) {
        // 1. Find the pending user in MongoDB
        TempUser pendingUser = tempUserRepository.findTopByPhoneAndEmailOrderByOtpCreatedAtDesc(
                        registrationDto.getPhone(), registrationDto.getEmail())
                .orElseThrow(() -> new IllegalStateException("Registration not found or expired."));
        userService.validateRegistrationInput(registrationDto);
        // 2. Verify OTP
        log.info("otp : {}", pendingUser.getOtp());
        if (!pendingUser.getOtp().equals(registrationDto.getOtp())) {
            throw new IllegalArgumentException("Invalid OTP.");
        }

//        signUpService.validateRegistrationInput(registrationDto);
        // 3. Check OTP expiration
        if (pendingUser.getOtpCreatedAt().toInstant().plusSeconds(300).isBefore(Instant.now())) {
            throw new IllegalArgumentException("OTP expired.");
        }

        userService.createUser(pendingUser);

        // 6. Delete temporary Mongo record
//        Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(newUser.getPhone(), registrationDto.getToken())
//        );
        tempUserRepository.delete(pendingUser);
//        return authService.getJwtTokensAfterAuthentication(authentication, response, req);


    }

    @Override
    public TempUserResponseDto getUserDetails(String email, String phone) {
        return tempUserMappedToResponse(tempUserRepository.findTopByPhoneOrEmailOrderByOtpCreatedAtDesc(phone, email)
                .orElseThrow(()-> new IllegalArgumentException(Constants.USER_NOT_FOUND)));
    }

    public void validateOtpRequest(TempUserDto dto) {
        Optional<TempUser> existing = tempUserRepository
                .findTopByPhoneAndEmailOrderByOtpCreatedAtDesc(dto.getPhone(), dto.getEmail());

        if (existing.isPresent()) {
            TempUser user = existing.get();
            long secondsSinceLastOtp = Duration.between(
                    user.getOtpCreatedAt().toInstant(), Instant.now()
            ).getSeconds();
            if (secondsSinceLastOtp < 60) {
                throw new IllegalStateException("OTP already sent. Try again after some time.");
            }
        }
    }

    private TempUserResponseDto tempUserMappedToResponse(TempUser tempUser){
        return TempUserResponseDto.builder()
                .email(tempUser.getEmail())
                .phone(tempUser.getPhone())
                .referralCode(tempUser.getReferralCode())
                .token(tempUser.getToken())
                .username(tempUser.getUsername())
                .roles(tempUser.getRoles())
                .build();
    }
}
