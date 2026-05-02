package com.memoryjournal.authservice.controller;

import com.memoryjournal.authservice.model.User;
import com.memoryjournal.authservice.security.JwtTokenProvider;
import com.memoryjournal.authservice.service.UserService;
import com.memoryjournal.common.dto.AuthResponseDTO;
import com.memoryjournal.common.dto.LoginDTO;
import com.memoryjournal.common.dto.SuccessResponse;
import com.memoryjournal.common.dto.TokenRefreshDTO;
import com.memoryjournal.common.dto.UserRegistrationDTO;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for authentication endpoints (register, login, token refresh, validation).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Register a new user.
     *
     * @param registrationDTO the user registration data
     * @return authentication response with JWT tokens
     */
    @PostMapping("/register")
    public ResponseEntity<SuccessResponse<AuthResponseDTO>> register(
            @Valid @RequestBody UserRegistrationDTO registrationDTO) {
        
        log.info("Registering new user: {}", registrationDTO.getUsername());
        
        // Register user
        User user = userService.registerUser(
                registrationDTO.getUsername(),
                registrationDTO.getEmail(),
                registrationDTO.getPassword(),
                registrationDTO.getFirstName(),
                registrationDTO.getLastName()
        );
        
        // Load user details for token generation
        UserDetails userDetails = userService.loadUserByUsername(user.getUsername());
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // Create response
        AuthResponseDTO authResponse = new AuthResponseDTO(
                accessToken,
                refreshToken,
                jwtTokenProvider.getRemainingTime(accessToken),
                jwtTokenProvider.getRemainingTime(refreshToken),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName()
        );
        
        SuccessResponse<AuthResponseDTO> response = new SuccessResponse<>(
                HttpStatus.CREATED.value(),
                "User registered successfully",
                authResponse
        );
        
        log.info("User registered successfully: {}", user.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Authenticate a user and return JWT tokens.
     *
     * @param loginDTO the login credentials
     * @return authentication response with JWT tokens
     */
    @PostMapping("/login")
    public ResponseEntity<SuccessResponse<AuthResponseDTO>> login(
            @Valid @RequestBody LoginDTO loginDTO) {
        
        log.info("Login attempt for user: {}", loginDTO.getUsername());
        
        // Authenticate user
        User user = userService.authenticateUser(loginDTO.getUsername(), loginDTO.getPassword());
        
        // Load user details for token generation
        UserDetails userDetails = userService.loadUserByUsername(user.getUsername());
        
        // Generate tokens
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // Create response
        AuthResponseDTO authResponse = new AuthResponseDTO(
                accessToken,
                refreshToken,
                jwtTokenProvider.getRemainingTime(accessToken),
                jwtTokenProvider.getRemainingTime(refreshToken),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName()
        );
        
        SuccessResponse<AuthResponseDTO> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Login successful",
                authResponse
        );
        
        log.info("Login successful for user: {}", user.getUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh an access token using a valid refresh token.
     *
     * @param refreshDTO the refresh token
     * @return new authentication response with refreshed tokens
     */
    @PostMapping("/refresh")
    public ResponseEntity<SuccessResponse<AuthResponseDTO>> refreshToken(
            @Valid @RequestBody TokenRefreshDTO refreshDTO) {
        
        log.info("Token refresh request");
        
        // Extract username from refresh token
        String username = jwtTokenProvider.getUsernameFromToken(refreshDTO.getRefreshToken());
        
        // Load user details
        UserDetails userDetails = userService.loadUserByUsername(username);
        
        // Refresh access token
        String newAccessToken = jwtTokenProvider.refreshAccessToken(
                refreshDTO.getRefreshToken(), userDetails);
        
        if (newAccessToken == null) {
            log.warn("Invalid refresh token for user: {}", username);
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }
        
        // Generate new refresh token (optional - can reuse old one if not expired)
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // Create response
        AuthResponseDTO authResponse = new AuthResponseDTO(
                newAccessToken,
                newRefreshToken,
                jwtTokenProvider.getRemainingTime(newAccessToken),
                jwtTokenProvider.getRemainingTime(newRefreshToken),
                username,
                userDetails.getUsername(), // email is username in this case
                null, // firstName not available from UserDetails
                null  // lastName not available from UserDetails
        );
        
        SuccessResponse<AuthResponseDTO> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Token refreshed successfully",
                authResponse
        );
        
        log.info("Token refreshed successfully for user: {}", username);
        return ResponseEntity.ok(response);
    }

    /**
     * Validate a JWT token.
     *
     * @param token the JWT token to validate
     * @return validation result
     */
    @PostMapping("/validate")
    public ResponseEntity<SuccessResponse<Boolean>> validateToken(
            @RequestParam String token) {
        
        log.info("Token validation request");
        
        boolean isValid = jwtTokenProvider.validateToken(token);
        
        SuccessResponse<Boolean> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                isValid ? "Token is valid" : "Token is invalid",
                isValid
        );
        
        log.info("Token validation result: {}", isValid);
        return ResponseEntity.ok(response);
    }

    /**
     * Get token information (username, expiration).
     *
     * @param token the JWT token
     * @return token information
     */
    @PostMapping("/token-info")
    public ResponseEntity<SuccessResponse<TokenInfoDTO>> getTokenInfo(
            @RequestParam String token) {
        
        log.info("Token info request");
        
        if (!jwtTokenProvider.validateToken(token)) {
            throw new IllegalArgumentException("Invalid token");
        }
        
        String username = jwtTokenProvider.getUsernameFromToken(token);
        long remainingTime = jwtTokenProvider.getRemainingTime(token);
        boolean isRefreshToken = jwtTokenProvider.isRefreshToken(token);
        
        TokenInfoDTO tokenInfo = new TokenInfoDTO(
                username,
                remainingTime,
                isRefreshToken
        );
        
        SuccessResponse<TokenInfoDTO> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Token information retrieved",
                tokenInfo
        );
        
        log.info("Token info retrieved for user: {}", username);
        return ResponseEntity.ok(response);
    }

    /**
     * DTO for token information response.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenInfoDTO {
        private String username;
        private long remainingTime; // in milliseconds
        private boolean isRefreshToken;
    }
}