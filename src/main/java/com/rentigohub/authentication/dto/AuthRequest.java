package com.rentigohub.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AuthRequest {

    @NotBlank(message = "Email cannot be blank")
    @Size(min = 3, max = 150, message = "Email must be between 3 and 130 characters")
//    @Email(message = "Email should be a valid email type")
    private String username;

    @NotBlank(message = "Token cannot be blank")
    private String token;

    @NotBlank(message = "OTP cannot be blank")
    @Size(min = 6, max = 6, message = "OTP must be 6 characters")
    private String otp;

}
