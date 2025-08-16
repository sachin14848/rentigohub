package com.rentigohub.user.dto;

import com.rentigohub.user.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponseDto {
    private String uuId;
    private String username;
    private String email;
    private String phoneNo;
    private Set<Role> roles;
    private String profileImageUrl;
    private LocalDateTime lastLoginAt;
}
