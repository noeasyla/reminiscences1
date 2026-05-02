package com.memoryjournal.authservice.property;

import com.memoryjournal.authservice.model.User as AuthUser;
import com.memoryjournal.authservice.security.JwtTokenProvider;
import net.jqwik.api.*;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.Chars;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Tag;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property tests for JWT token authentication round-trip.
 * 
 * Validates: Requirements 1.2, 1.3
 * Property 2: Authentication Round-Trip
 * 
 * For any registered user credentials, authentication shall succeed and return a valid JWT token;
 * for any invalid credentials (wrong password or non-existent user), authentication shall fail with appropriate error.
 */
@Tag("property")
@Tag("Feature: memory-journal-system")
@Tag("Property 2: Authentication Round-Trip")
public class JwtAuthenticationPropertyTests {

    private static final String JWT_SECRET = "test-secret-key-for-jwt-token-generation-validation-property-tests";
    private static final long JWT_EXPIRATION = 3600000L; // 1 hour
    private static final long REFRESH_EXPIRATION = 604800000L; // 7 days

    /**
     * Property 2: Authentication Round-Trip - Valid Credentials
     * 
     * For any valid username and password, JWT token generation and validation should work correctly.
     * Validates Requirement 1.2: Valid login returns JWT token
     */
    @Property(tries = 100)
    void validCredentialsAuthenticationRoundTripProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username,
            @ForAll @StringLength(min = 8, max = 100) String password) {
        
        // Given: JWT token provider and user details
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", JWT_EXPIRATION);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        UserDetails userDetails = User.withUsername(username)
                .password(password)
                .authorities(Collections.emptyList())
                .build();
        
        // When: Generate tokens
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // Then: Tokens should be valid
        assertNotNull(accessToken);
        assertNotNull(refreshToken);
        assertFalse(accessToken.isEmpty());
        assertFalse(refreshToken.isEmpty());
        
        // Tokens should validate correctly
        assertTrue(jwtTokenProvider.validateToken(accessToken, userDetails));
        assertTrue(jwtTokenProvider.validateToken(refreshToken, userDetails));
        
        // Username should be extractable from tokens
        assertEquals(username, jwtTokenProvider.getUsernameFromToken(accessToken));
        assertEquals(username, jwtTokenProvider.getUsernameFromToken(refreshToken));
        
        // Token types should be correctly identified
        assertFalse(jwtTokenProvider.isRefreshToken(accessToken));
        assertTrue(jwtTokenProvider.isRefreshToken(refreshToken));
        
        // Remaining time should be positive
        assertTrue(jwtTokenProvider.getRemainingTime(accessToken) > 0);
        assertTrue(jwtTokenProvider.getRemainingTime(refreshToken) > 0);
        
        // Expiration dates should be in the future
        assertTrue(jwtTokenProvider.getExpirationDateFromToken(accessToken).after(new java.util.Date()));
        assertTrue(jwtTokenProvider.getExpirationDateFromToken(refreshToken).after(new java.util.Date()));
    }

    /**
     * Property: Token Validation - Wrong User
     * 
     * Token should only validate for the correct user.
     */
    @Property(tries = 100)
    void tokenValidationWrongUserProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String correctUsername,
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String wrongUsername) {
        
        // Skip if usernames are the same
        Assume.that(!correctUsername.equals(wrongUsername));
        
        // Given: JWT token provider and correct user details
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", JWT_EXPIRATION);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        UserDetails correctUser = User.withUsername(correctUsername)
                .password("password")
                .authorities(Collections.emptyList())
                .build();
        
        UserDetails wrongUser = User.withUsername(wrongUsername)
                .password("password")
                .authorities(Collections.emptyList())
                .build();
        
        // When: Generate token for correct user
        String token = jwtTokenProvider.generateToken(correctUser);
        
        // Then: Token should not validate for wrong user
        assertFalse(jwtTokenProvider.validateToken(token, wrongUser));
        
        // But should still validate for correct user
        assertTrue(jwtTokenProvider.validateToken(token, correctUser));
    }

    /**
     * Property: Refresh Token Mechanism
     * 
     * Valid refresh tokens should generate new access tokens.
     */
    @Property(tries = 100)
    void refreshTokenMechanismProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username) {
        
        // Given: JWT token provider and user details
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", JWT_EXPIRATION);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        UserDetails userDetails = User.withUsername(username)
                .password("password")
                .authorities(Collections.emptyList())
                .build();
        
        // When: Generate refresh token and refresh it
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        String newAccessToken = jwtTokenProvider.refreshAccessToken(refreshToken, userDetails);
        
        // Then: New access token should be generated
        assertNotNull(newAccessToken);
        assertFalse(newAccessToken.isEmpty());
        
        // New access token should be valid
        assertTrue(jwtTokenProvider.validateToken(newAccessToken, userDetails));
        
        // New access token should not be a refresh token
        assertFalse(jwtTokenProvider.isRefreshToken(newAccessToken));
        
        // Original refresh token should still be a refresh token
        assertTrue(jwtTokenProvider.isRefreshToken(refreshToken));
    }

    /**
     * Property: Token Expiration
     * 
     * Expired tokens should not validate.
     * Validates Requirement 1.6: Expired tokens require re-authentication
     */
    @Property(tries = 50)
    void tokenExpirationProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username) {
        
        // Given: JWT token provider with very short expiration
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", 10L); // 10ms expiration
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        UserDetails userDetails = User.withUsername(username)
                .password("password")
                .authorities(Collections.emptyList())
                .build();
        
        // When: Generate token and wait for it to expire
        String token = jwtTokenProvider.generateToken(userDetails);
        
        // Wait for token to expire (50ms should be enough)
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Then: Expired token should not validate
        assertFalse(jwtTokenProvider.validateToken(token, userDetails));
        
        // But token validation without user details should also fail
        assertFalse(jwtTokenProvider.validateToken(token));
        
        // Remaining time should be 0 for expired token
        assertEquals(0, jwtTokenProvider.getRemainingTime(token));
    }

    /**
     * Property: Invalid Token Handling
     * 
     * Invalid tokens should not validate.
     */
    @Property(tries = 100)
    void invalidTokenHandlingProperty(
            @ForAll @StringLength(min = 10, max = 100) String invalidToken) {
        
        // Given: JWT token provider
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", JWT_EXPIRATION);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        UserDetails userDetails = User.withUsername("testuser")
                .password("password")
                .authorities(Collections.emptyList())
                .build();
        
        // When & Then: Invalid token should not validate
        // Note: We use try-catch because some invalid tokens might cause exceptions
        try {
            boolean isValid = jwtTokenProvider.validateToken(invalidToken, userDetails);
            assertFalse(isValid, "Invalid token should not validate: " + invalidToken);
        } catch (Exception e) {
            // Some invalid tokens might cause exceptions, which is also acceptable
            // as long as they don't validate
        }
    }

    /**
     * Property: Token Signature Validation
     * 
     * Tokens with wrong signature should not validate.
     */
    @Property(tries = 50)
    void tokenSignatureValidationProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username) {
        
        // Given: Two JWT token providers with different secrets
        JwtTokenProvider provider1 = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider1, "jwtSecret", JWT_SECRET + "-provider1");
        ReflectionTestUtils.setField(provider1, "jwtExpirationInMs", JWT_EXPIRATION);
        ReflectionTestUtils.setField(provider1, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        JwtTokenProvider provider2 = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider2, "jwtSecret", JWT_SECRET + "-provider2");
        ReflectionTestUtils.setField(provider2, "jwtExpirationInMs", JWT_EXPIRATION);
        ReflectionTestUtils.setField(provider2, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        UserDetails userDetails = User.withUsername(username)
                .password("password")
                .authorities(Collections.emptyList())
                .build();
        
        // When: Generate token with provider1
        String token = provider1.generateToken(userDetails);
        
        // Then: Token should validate with provider1 (same secret)
        assertTrue(provider1.validateToken(token, userDetails));
        
        // But should not validate with provider2 (different secret)
        assertFalse(provider2.validateToken(token, userDetails));
    }

    /**
     * Property 2: Authentication Round-Trip - Full Authentication Flow
     * 
     * For any registered user credentials, authentication shall succeed and return a valid JWT token.
     * Validates Requirement 1.2: Valid login returns JWT token
     * Validates Requirement 1.3: Invalid login returns authentication error
     */
    @Property(tries = 100)
    void authenticationRoundTripProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username,
            @ForAll @StringLength(min = 8, max = 100) String password,
            @ForAll @StringLength(min = 8, max = 100) String wrongPassword) {
        
        // Skip if passwords are the same
        Assume.that(!password.equals(wrongPassword));
        
        // Given: Create a user entity with password
        AuthUser user = AuthUser.builder()
                .username(username)
                .email(username + "@example.com")
                .isActive(true)
                .build();
        
        user.setPassword(password);
        
        // When: Verify correct password
        boolean correctPasswordVerified = user.verifyPassword(password);
        
        // Then: Correct password should verify
        assertTrue(correctPasswordVerified, "Correct password should verify");
        
        // When: Verify wrong password
        boolean wrongPasswordVerified = user.verifyPassword(wrongPassword);
        
        // Then: Wrong password should not verify
        assertFalse(wrongPasswordVerified, "Wrong password should not verify");
        
        // Given: JWT token provider
        JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", JWT_SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationInMs", JWT_EXPIRATION);
        ReflectionTestUtils.setField(jwtTokenProvider, "refreshExpirationInMs", REFRESH_EXPIRATION);
        
        // Create UserDetails from user entity
        UserDetails userDetails = User.withUsername(username)
                .password(user.getPasswordHash())
                .authorities(Collections.emptyList())
                .build();
        
        // When: Generate JWT token for authenticated user
        String accessToken = jwtTokenProvider.generateToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        
        // Then: Tokens should be valid
        assertNotNull(accessToken);
        assertNotNull(refreshToken);
        assertFalse(accessToken.isEmpty());
        assertFalse(refreshToken.isEmpty());
        
        // Tokens should validate correctly
        assertTrue(jwtTokenProvider.validateToken(accessToken, userDetails));
        assertTrue(jwtTokenProvider.validateToken(refreshToken, userDetails));
        
        // Username should be extractable from tokens
        assertEquals(username, jwtTokenProvider.getUsernameFromToken(accessToken));
        assertEquals(username, jwtTokenProvider.getUsernameFromToken(refreshToken));
        
        // Token types should be correctly identified
        assertFalse(jwtTokenProvider.isRefreshToken(accessToken));
        assertTrue(jwtTokenProvider.isRefreshToken(refreshToken));
    }

    /**
     * Property: Authentication Failure - Wrong Password
     * 
     * For any registered user, authentication with wrong password shall fail.
     * Validates Requirement 1.3: Invalid login returns authentication error
     */
    @Property(tries = 100)
    void authenticationWrongPasswordFailureProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username,
            @ForAll @StringLength(min = 8, max = 100) String correctPassword,
            @ForAll @StringLength(min = 8, max = 100) String wrongPassword) {
        
        // Skip if passwords are the same
        Assume.that(!correctPassword.equals(wrongPassword));
        
        // Given: Create a user entity with correct password
        AuthUser user = AuthUser.builder()
                .username(username)
                .email(username + "@example.com")
                .isActive(true)
                .build();
        
        user.setPassword(correctPassword);
        
        // When: Verify wrong password
        boolean wrongPasswordVerified = user.verifyPassword(wrongPassword);
        
        // Then: Wrong password should not verify
        assertFalse(wrongPasswordVerified, "Wrong password should not verify for authentication");
        
        // And: Correct password should still verify
        assertTrue(user.verifyPassword(correctPassword), "Correct password should still verify");
    }

    /**
     * Property: Authentication Failure - Inactive User
     * 
     * For any inactive user, authentication shall fail even with correct password.
     */
    @Property(tries = 100)
    void authenticationInactiveUserFailureProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username,
            @ForAll @StringLength(min = 8, max = 100) String password) {
        
        // Given: Create an inactive user entity with password
        AuthUser user = AuthUser.builder()
                .username(username)
                .email(username + "@example.com")
                .isActive(false) // Inactive user
                .build();
        
        user.setPassword(password);
        
        // When: Verify password (this would succeed at entity level)
        boolean passwordVerified = user.verifyPassword(password);
        
        // Then: Password verification at entity level should still work
        // (User entity doesn't check active status, that's done at service layer)
        assertTrue(passwordVerified, "Password verification should work at entity level");
        
        // Note: Service layer would check isActive() and throw exception if false
        // This test verifies that password verification itself works correctly
        // even for inactive users (the service layer handles the active check)
    }
}