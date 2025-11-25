package com.storytail.user.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {

    private String token;
    private String refreshToken;
    private LocalDateTime expiresAt;
    private UserResponseDto user;

    public AuthResponseDto(String token, String refreshToken, LocalDateTime expiresAt) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.expiresAt = expiresAt;
    }
}