package com.rentigohub.user.services;

import com.rentigohub.registration.dto.TempUserDto;
import com.rentigohub.registration.entity.TempUser;
import com.rentigohub.user.dto.UserResponseDto;
import com.rentigohub.user.entity.UserEntity;

public interface UserService {

    void createUser(TempUser tempUser);

    void validateRegistrationInput(TempUserDto dto);

    void updateToken(String mail, String token);

    UserEntity getUserByEmail(String email);

    UserResponseDto getUserDetailsByEmail(String email);
}
