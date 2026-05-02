package com.memoryjournal.authservice.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Unit tests for JwtTokenProvider.
 */
@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    
    @Mock
    private UserDetails userDetails;
    
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_SECRET = "test-secret-key-for-jwt-token-generation-validation";
    private static final long TEST_EXPIRATION = 3600000L; // 1 hour
    private static final long TEST_REFRESH_EXPIRATION = 604800000L; // 7 days

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        
        // Set private fields using reflection
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", TEST_EXPIRATION);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpirationInMs", TEST_REFRESH_EXPIRATION);
        
        // Mock user details
        when(userDetails.getUsername()).thenReturn(TEST_USERNAME);
    }

    @Test
    void generateToken_ValidUserDetails_ReturnsToken() {
        // When
        String token = jwtTokenProvider.generateToken(userDetails);
        
        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void generateRefreshToken_ValidUserDetails_ReturnsToken() {
        // When
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // Then
        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
    }

    @Test
    void getUsernameFromToken_ValidToken_ReturnsUsername() {
        // Given
        String token = jwtTokenProvider.generateToken(userDetails);
        
        // When
        String username = jwtTokenProvider.getUsernameFromToken(token);
        
        // Then
        assertEquals(TEST_USERNAME, username);
    }

    @Test
    void validateToken_ValidTokenAndUserDetails_ReturnsTrue() {
        // Given
        String token = jwtTokenProvider.generateToken(userDetails);
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(token, userDetails);
        
        // Then
        assertTrue(isValid);
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() {
        // Given
        String invalidToken = "invalid.jwt.token";
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(invalidToken, userDetails);
        
        // Then
        assertFalse(isValid);
    }

    @Test
    void validateToken_ExpiredToken_ReturnsFalse() {
        // Given - create token with very short expiration
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", 1L);
        String token = jwtTokenProvider.generateToken(userDetails);
        
        // Wait for token to expire
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Reset expiration
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", TEST_EXPIRATION);
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(token, userDetails);
        
        // Then
        assertFalse(isValid);
    }

    @Test
    void validateToken_WrongUser_ReturnsFalse() {
        // Given
        String token = jwtTokenProvider.generateToken(userDetails);
        
        UserDetails wrongUser = User.withUsername("wronguser")
                .password("password")
                .authorities(Collections.emptyList())
                .build();
        
        // When
        boolean isValid = jwtTokenProvider.validateToken(token, wrongUser);
        
        // Then
        assertFalse(isValid);
    }

    @Test
    void isRefreshToken_RefreshToken_ReturnsTrue() {
        // Given
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // When
        boolean isRefresh = jwtTokenProvider.isRefreshToken(refreshToken);
        
        // Then
        assertTrue(isRefresh);
    }

    @Test
    void isRefreshToken_AccessToken_ReturnsFalse() {
        // Given
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        
        // When
        boolean isRefresh = jwtTokenProvider.isRefreshToken(accessToken);
        
        // Then
        assertFalse(isRefresh);
    }

    @Test
    void refreshAccessToken_ValidRefreshToken_ReturnsNewAccessToken() {
        // Given
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // When
        String newAccessToken = jwtTokenProvider.refreshAccessToken(refreshToken, userDetails);
        
        // Then
        assertNotNull(newAccessToken);
        assertFalse(newAccessToken.isEmpty());
        assertNotEquals(refreshToken, newAccessToken);
    }

    @Test
    void refreshAccessToken_InvalidRefreshToken_ReturnsNull() {
        // Given
        String invalidRefreshToken = "invalid.refresh.token";
        
        // When
        String newAccessToken = jwtTokenProvider.refreshAccessToken(invalidRefreshToken, userDetails);
        
        // Then
        assertNull(newAccessToken);
    }

    @Test
    void refreshAccessToken_AccessTokenInsteadOfRefreshToken_ReturnsNull() {
        // Given
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        
        // When
        String newAccessToken = jwtTokenProvider.refreshAccessToken(accessToken, userDetails);
        
        // Then
        assertNull(newAccessToken);
    }

    @Test
    void getRemainingTime_ValidToken_ReturnsPositiveValue() {
        // Given
        String token = jwtTokenProvider.generateToken(userDetails);
        
        // When
        long remainingTime = jwtTokenProvider.getRemainingTime(token);
        
        // Then
        assertTrue(remainingTime > 0);
        assertTrue(remainingTime <= TEST_EXPIRATION);
    }

    @Test
    void getRemainingTime_InvalidToken_ReturnsZero() {
        // Given
        String invalidToken = "invalid.jwt.token";
        
        // When
        long remainingTime = jwtTokenProvider.getRemainingTime(invalidToken);
        
        // Then
        assertEquals(0, remainingTime);
    }

    @Test
    void getExpirationDateFromToken_ValidToken_ReturnsFutureDate() {
        // Given
        String token = jwtTokenProvider.generateToken(userDetails);
        
        // When
        java.util.Date expiration = jwtTokenProvider.getExpirationDateFromToken(token);
        
        // Then
        assertNotNull(expiration);
        assertTrue(expiration.after(new java.util.Date()));
    }
}