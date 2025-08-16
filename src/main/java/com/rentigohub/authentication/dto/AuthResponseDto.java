package com.rentigohub.authentication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.rentigohub.user.dto.UserResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDto {

    private String accessToken;
    private long accessTokenExpiry;
    private TokenType tokenType;
    private UserResponseDto user;

}
