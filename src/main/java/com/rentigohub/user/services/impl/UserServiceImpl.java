package com.rentigohub.user.services.impl;

import com.rentigohub.registration.dto.TempUserDto;
import com.rentigohub.registration.entity.TempUser;
import com.rentigohub.user.Mapper.UserMapper;
import com.rentigohub.user.dto.UserResponseDto;
import com.rentigohub.user.entity.UserEntity;
import com.rentigohub.user.repo.UserRepository;
import com.rentigohub.user.services.UserService;
import com.rentigohub.utils.Constants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    @Transactional
    @Override
    public void createUser(TempUser tempUser) {
        if (!Boolean.TRUE.equals(tempUser.getAcceptedTermsAndConditions())) {
            throw new IllegalStateException("User has not accepted terms and conditions.");
        }

        String generatedPassword = UUID.randomUUID().toString();
        String encodedPassword = passwordEncoder.encode(generatedPassword);

        UserEntity user = UserEntity.builder()
                .username(tempUser.getUsername())
                .email(tempUser.getEmail())
                .phoneNo(tempUser.getPhone())
                .password(encodedPassword)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .roles(tempUser.getRoles())
                .build();

        userRepository.save(user);
    }

    @Override
    public void validateRegistrationInput(TempUserDto dto) {
        if (!Boolean.TRUE.equals(dto.getAcceptedTermsAndConditions())) {
            throw new IllegalStateException("User has not accepted terms and conditions.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        if (userRepository.existsByPhoneNo(dto.getPhone())) {
            throw new IllegalArgumentException("Phone number already registered");
        }

//        if (dto.getReferralCode() != null && !referralCodeService.existsByCode(dto.getReferralCode())) {
//            throw new IllegalArgumentException("Referral code is invalid");
//        }
    }

    @Override
    public void updateToken(String mail, String token) {
        UserEntity user = userRepository.findByEmail(mail).orElseThrow(() -> new IllegalArgumentException(Constants.USER_NOT_FOUND));
        String encodedToken = passwordEncoder.encode(token);
        user.setPassword(encodedToken);
        userRepository.save(user);
    }

    @Override
    public UserEntity getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException(Constants.USER_NOT_FOUND));
    }

    @Override
    public UserResponseDto getUserDetailsByEmail(String email) {
        UserEntity user = getUserByEmail(email);
        return UserMapper.toDto(user);
    }


}
