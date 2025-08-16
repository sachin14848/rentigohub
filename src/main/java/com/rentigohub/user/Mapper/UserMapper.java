package com.rentigohub.user.Mapper;

import com.rentigohub.user.dto.UserResponseDto;
import com.rentigohub.user.entity.UserEntity;

public class UserMapper {
    public static UserResponseDto toDto(UserEntity user) {
        return UserResponseDto.builder()
                .uuId(user.getUuId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phoneNo(user.getPhoneNo())
                .roles(user.getRoles())
                .profileImageUrl(user.getProfileImageUrl())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

}
