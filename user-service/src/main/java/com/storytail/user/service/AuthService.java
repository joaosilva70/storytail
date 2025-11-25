package com.storytail.user.service;

import com.storytail.user.exception.InvalidCredentialsException;
import com.storytail.user.exception.InvalidTokenException;
import com.storytail.user.exception.UserNotFoundException;
import com.storytail.user.model.dto.AuthResponseDto;
import com.storytail.user.model.dto.RefreshTokenDto;
import com.storytail.user.model.dto.UserLoginDto;
import com.storytail.user.model.dto.UserResponseDto;
import com.storytail.user.model.entity.User;
import com.storytail.user.repository.UserRepository;
import com.storytail.user.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Authenticate user and generate tokens
     */
    @Transactional(readOnly = true)
    public AuthResponseDto login(UserLoginDto dto) {
        log.debug("Login attempt for email: {}", dto.getEmail());

        // Find user by email
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: user not found with email - {}", dto.getEmail());
                    return new InvalidCredentialsException("Invalid email or password.");
                });

        // Validate password
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            log.warn("Login failed: invalid password for email - {}", dto.getEmail());
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        // Generate tokens
        String accessToken = jwtTokenProvider.generateToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        LocalDateTime expiresAt = jwtTokenProvider.calculateExpirationTime();

        log.info("User logged in successfully: {} (ID: {})", user.getEmail(), user.getId());

        // Build user response
        UserResponseDto userResponse = new UserResponseDto();
        userResponse.setUserId(user.getId());
        userResponse.setUserType(user.getUserType());
        userResponse.setName(user.getName());
        userResponse.setEmail(user.getEmail());
        userResponse.setPhone(user.getPhone());
        userResponse.setCreatedAt(user.getCreatedAt());

        // Build auth response
        AuthResponseDto response = new AuthResponseDto();
        response.setToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresAt(expiresAt);
        response.setUser(userResponse);

        return response;
    }

    /**
     * Refresh access token using refresh token
     */
    @Transactional(readOnly = true)
    public AuthResponseDto refreshToken(RefreshTokenDto dto) {
        log.debug("Refresh token request");

        // Validate refresh token
        if (!jwtTokenProvider.validateToken(dto.getRefreshToken())) {
            log.warn("Refresh token invalid or expired");
            throw new InvalidTokenException("Invalid or expired refresh token.");
        }

        // Extract user ID from refresh token
        Long userId = jwtTokenProvider.getUserIdFromToken(dto.getRefreshToken());

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("Refresh token failed: user not found with ID - {}", userId);
                    return new UserNotFoundException("User not found.");
                });

        // Generate new access token
        String newAccessToken = jwtTokenProvider.generateToken(user);
        LocalDateTime expiresAt = jwtTokenProvider.calculateExpirationTime();

        log.info("Access token refreshed for user: {} (ID: {})", user.getEmail(), user.getId());

        // Build response (reuse the same refresh token)
        AuthResponseDto response = new AuthResponseDto();
        response.setToken(newAccessToken);
        response.setRefreshToken(dto.getRefreshToken());
        response.setExpiresAt(expiresAt);

        return response;
    }
}