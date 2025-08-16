package com.rentigohub.registration.dto;

import com.rentigohub.user.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TempUserResponseDto {

    private String username;
    private String phone;
    private String email;
    private String referralCode;

    private String token; // Token issued after OTP verification or registration
    private Set<Role> roles = new HashSet<>();

}
