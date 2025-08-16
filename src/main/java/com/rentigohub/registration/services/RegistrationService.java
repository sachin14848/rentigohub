package com.rentigohub.registration.services;

import com.rentigohub.registration.dto.TempUserDto;
import com.rentigohub.registration.dto.TempUserResponseDto;

public interface RegistrationService {

    TempUserResponseDto createUser(TempUserDto tempUserDto);

    void verifyUserRegistration(TempUserDto tempUserDto);

    TempUserResponseDto getUserDetails(String email, String phone);

}
