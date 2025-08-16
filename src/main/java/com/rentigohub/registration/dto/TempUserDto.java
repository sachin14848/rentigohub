package com.rentigohub.registration.dto;

import com.rentigohub.user.entity.Role;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TempUserDto {

    @NotBlank(message = "Username is required")
    private String username;

    @Pattern(
            regexp = "^\\+[1-9]\\d{7,14}$",
            message = "Phone number must be in valid international format (e.g., +14155552671)"
    )
    @NotBlank(message = "Phone number is required")
    private String phone;


    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @Size(max = 10, message = "Referral code should not exceed 10 characters")
    private String referralCode;

    @NotNull(message = "Terms and Conditions acceptance is required")
    private Boolean acceptedTermsAndConditions;

    @NotEmpty(message = "At least one role must be provided")
    private Set<@NotNull Role> roles;

    private String token;

    private String otp;

}

