package com.storytail.user.model.dto;

import com.storytail.user.model.enums.UserType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long userId;
    private UserType userType;
    private String name;
    private String email;
    private String phone;
    private LocalDateTime createdAt;
    private String message;
}