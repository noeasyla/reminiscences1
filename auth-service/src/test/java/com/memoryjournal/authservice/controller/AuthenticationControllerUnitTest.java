package com.memoryjournal.authservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoryjournal.authservice.model.User;
import com.memoryjournal.authservice.security.JwtTokenProvider;
import com.memoryjournal.authservice.service.UserService;
import com.memoryjournal.common.dto.AuthResponseDTO;
import com.memoryjournal.common.dto.LoginDTO;
import com.memoryjournal.common.dto.SuccessResponse;
import com.memoryjournal.common.dto.TokenRefreshDTO;
import com.memoryjournal.common.dto.UserRegistrationDTO;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthenticationController.
 * 
 * These tests mock all dependencies to test the controller in isolation.
 * 
 * Validates: Requirements 7.1, 7.2
 * - 7.1: Test suite includes unit tests covering normal operation
 * - 7.2: Test suite includes unit tests covering edge cases and error conditions
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationController Unit Tests")
class AuthenticationControllerUnitTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthenticationController authenticationController;

    private ObjectMapper objectMapper;
    
    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_PASSWORD = "TestPassword123";
    private static final String TEST_FIRST_NAME = "Test";
    private static final String TEST_LAST_NAME = "User";
    private static final String TEST_ACCESS_TOKEN = "test.access.token";
    private static final String TEST_REFRESH_TOKEN = "test.refresh.token";
    private static final long TEST_ACCESS_TOKEN_REMAINING_TIME = 3600000L; // 1 hour
    private static final long TEST_REFRESH_TOKEN_REMAINING_TIME = 604800000L; // 7 days

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("Registration Endpoint Tests")
    class RegistrationTests {

        @Test
        @DisplayName("Register with valid data should return success response with tokens")
        void register_ValidData_ReturnsSuccessResponse() {
            // Given
            UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                    TEST_USERNAME,
                    TEST_EMAIL,
                    TEST_PASSWORD,
                    TEST_FIRST_NAME,
                    TEST_LAST_NAME
            );

            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .firstName(TEST_FIRST_NAME)
                    .lastName(TEST_LAST_NAME)
                    .isActive(true)
                    .build();

            UserDetails mockUserDetails = org.springframework.security.core.userdetails.User
                    .withUsername(TEST_USERNAME)
                    .password("hashedPassword")
                    .authorities("ROLE_USER")
                    .build();

            when(userService.registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME))
                    .thenReturn(mockUser);
            when(userService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
            when(jwtTokenProvider.generateToken(mockUserDetails)).thenReturn(TEST_ACCESS_TOKEN);
            when(jwtTokenProvider.generateRefreshToken(mockUserDetails)).thenReturn(TEST_REFRESH_TOKEN);
            when(jwtTokenProvider.getRemainingTime(TEST_ACCESS_TOKEN)).thenReturn(TEST_ACCESS_TOKEN_REMAINING_TIME);
            when(jwtTokenProvider.getRemainingTime(TEST_REFRESH_TOKEN)).thenReturn(TEST_REFRESH_TOKEN_REMAINING_TIME);

            // When
            ResponseEntity<SuccessResponse<AuthResponseDTO>> response = 
                    authenticationController.register(registrationDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            
            SuccessResponse<AuthResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(201, successResponse.getStatus());
            assertEquals("User registered successfully", successResponse.getMessage());
            
            AuthResponseDTO authResponse = successResponse.getData();
            assertNotNull(authResponse);
            assertEquals(TEST_ACCESS_TOKEN, authResponse.getAccessToken());
            assertEquals(TEST_REFRESH_TOKEN, authResponse.getRefreshToken());
            assertEquals(TEST_USERNAME, authResponse.getUsername());
            assertEquals(TEST_EMAIL, authResponse.getEmail());
            assertEquals(TEST_FIRST_NAME, authResponse.getFirstName());
            assertEquals(TEST_LAST_NAME, authResponse.getLastName());

            verify(userService).registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME);
            verify(userService).loadUserByUsername(TEST_USERNAME);
            verify(jwtTokenProvider).generateToken(mockUserDetails);
            verify(jwtTokenProvider).generateRefreshToken(mockUserDetails);
        }

        @Test
        @DisplayName("Register with duplicate username should propagate exception")
        void register_DuplicateUsername_ThrowsException() {
            // Given
            UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                    TEST_USERNAME,
                    TEST_EMAIL,
                    TEST_PASSWORD,
                    TEST_FIRST_NAME,
                    TEST_LAST_NAME
            );

            when(userService.registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME))
                    .thenThrow(new IllegalArgumentException("Username already exists: " + TEST_USERNAME));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.register(registrationDTO)
            );
            
            assertEquals("Username already exists: " + TEST_USERNAME, exception.getMessage());
            verify(userService).registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME);
            verifyNoInteractions(jwtTokenProvider);
        }

        @Test
        @DisplayName("Register with duplicate email should propagate exception")
        void register_DuplicateEmail_ThrowsException() {
            // Given
            UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                    TEST_USERNAME,
                    TEST_EMAIL,
                    TEST_PASSWORD,
                    TEST_FIRST_NAME,
                    TEST_LAST_NAME
            );

            when(userService.registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME))
                    .thenThrow(new IllegalArgumentException("Email already exists: " + TEST_EMAIL));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.register(registrationDTO)
            );
            
            assertEquals("Email already exists: " + TEST_EMAIL, exception.getMessage());
            verify(userService).registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME);
            verifyNoInteractions(jwtTokenProvider);
        }
    }

    @Nested
    @DisplayName("Login Endpoint Tests")
    class LoginTests {

        @Test
        @DisplayName("Login with valid credentials should return success response with tokens")
        void login_ValidCredentials_ReturnsSuccessResponse() {
            // Given
            LoginDTO loginDTO = new LoginDTO(TEST_USERNAME, TEST_PASSWORD);

            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .firstName(TEST_FIRST_NAME)
                    .lastName(TEST_LAST_NAME)
                    .isActive(true)
                    .build();

            UserDetails mockUserDetails = org.springframework.security.core.userdetails.User
                    .withUsername(TEST_USERNAME)
                    .password("hashedPassword")
                    .authorities("ROLE_USER")
                    .build();

            when(userService.authenticateUser(TEST_USERNAME, TEST_PASSWORD)).thenReturn(mockUser);
            when(userService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
            when(jwtTokenProvider.generateToken(mockUserDetails)).thenReturn(TEST_ACCESS_TOKEN);
            when(jwtTokenProvider.generateRefreshToken(mockUserDetails)).thenReturn(TEST_REFRESH_TOKEN);
            when(jwtTokenProvider.getRemainingTime(TEST_ACCESS_TOKEN)).thenReturn(TEST_ACCESS_TOKEN_REMAINING_TIME);
            when(jwtTokenProvider.getRemainingTime(TEST_REFRESH_TOKEN)).thenReturn(TEST_REFRESH_TOKEN_REMAINING_TIME);

            // When
            ResponseEntity<SuccessResponse<AuthResponseDTO>> response = 
                    authenticationController.login(loginDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<AuthResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Login successful", successResponse.getMessage());
            
            AuthResponseDTO authResponse = successResponse.getData();
            assertNotNull(authResponse);
            assertEquals(TEST_ACCESS_TOKEN, authResponse.getAccessToken());
            assertEquals(TEST_REFRESH_TOKEN, authResponse.getRefreshToken());
            assertEquals(TEST_USERNAME, authResponse.getUsername());
            assertEquals(TEST_EMAIL, authResponse.getEmail());

            verify(userService).authenticateUser(TEST_USERNAME, TEST_PASSWORD);
            verify(userService).loadUserByUsername(TEST_USERNAME);
            verify(jwtTokenProvider).generateToken(mockUserDetails);
            verify(jwtTokenProvider).generateRefreshToken(mockUserDetails);
        }

        @Test
        @DisplayName("Login with invalid password should propagate exception")
        void login_InvalidPassword_ThrowsException() {
            // Given
            LoginDTO loginDTO = new LoginDTO(TEST_USERNAME, "WrongPassword123");

            when(userService.authenticateUser(TEST_USERNAME, "WrongPassword123"))
                    .thenThrow(new IllegalArgumentException("Invalid password"));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.login(loginDTO)
            );
            
            assertEquals("Invalid password", exception.getMessage());
            verify(userService).authenticateUser(TEST_USERNAME, "WrongPassword123");
            verifyNoInteractions(jwtTokenProvider);
        }

        @Test
        @DisplayName("Login with non-existent user should propagate exception")
        void login_NonExistentUser_ThrowsException() {
            // Given
            LoginDTO loginDTO = new LoginDTO("nonexistent", TEST_PASSWORD);

            when(userService.authenticateUser("nonexistent", TEST_PASSWORD))
                    .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException(
                            "User not found with username: nonexistent"));

            // When & Then
            org.springframework.security.core.userdetails.UsernameNotFoundException exception = assertThrows(
                    org.springframework.security.core.userdetails.UsernameNotFoundException.class,
                    () -> authenticationController.login(loginDTO)
            );
            
            assertTrue(exception.getMessage().contains("User not found with username: nonexistent"));
            verify(userService).authenticateUser("nonexistent", TEST_PASSWORD);
            verifyNoInteractions(jwtTokenProvider);
        }

        @Test
        @DisplayName("Login with inactive user should propagate exception")
        void login_InactiveUser_ThrowsException() {
            // Given
            LoginDTO loginDTO = new LoginDTO(TEST_USERNAME, TEST_PASSWORD);

            when(userService.authenticateUser(TEST_USERNAME, TEST_PASSWORD))
                    .thenThrow(new IllegalArgumentException("User account is inactive"));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.login(loginDTO)
            );
            
            assertEquals("User account is inactive", exception.getMessage());
            verify(userService).authenticateUser(TEST_USERNAME, TEST_PASSWORD);
            verifyNoInteractions(jwtTokenProvider);
        }
    }

    @Nested
    @DisplayName("Token Refresh Endpoint Tests")
    class TokenRefreshTests {

        @Test
        @DisplayName("Refresh token with valid refresh token should return new tokens")
        void refreshToken_ValidRefreshToken_ReturnsNewTokens() {
            // Given
            TokenRefreshDTO refreshDTO = new TokenRefreshDTO(TEST_REFRESH_TOKEN);

            UserDetails mockUserDetails = org.springframework.security.core.userdetails.User
                    .withUsername(TEST_USERNAME)
                    .password("hashedPassword")
                    .authorities("ROLE_USER")
                    .build();

            when(jwtTokenProvider.getUsernameFromToken(TEST_REFRESH_TOKEN)).thenReturn(TEST_USERNAME);
            when(userService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
            when(jwtTokenProvider.refreshAccessToken(TEST_REFRESH_TOKEN, mockUserDetails))
                    .thenReturn("new.access.token");
            when(jwtTokenProvider.generateRefreshToken(mockUserDetails)).thenReturn("new.refresh.token");
            when(jwtTokenProvider.getRemainingTime("new.access.token")).thenReturn(TEST_ACCESS_TOKEN_REMAINING_TIME);
            when(jwtTokenProvider.getRemainingTime("new.refresh.token")).thenReturn(TEST_REFRESH_TOKEN_REMAINING_TIME);

            // When
            ResponseEntity<SuccessResponse<AuthResponseDTO>> response = 
                    authenticationController.refreshToken(refreshDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<AuthResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Token refreshed successfully", successResponse.getMessage());
            
            AuthResponseDTO authResponse = successResponse.getData();
            assertNotNull(authResponse);
            assertEquals("new.access.token", authResponse.getAccessToken());
            assertEquals("new.refresh.token", authResponse.getRefreshToken());
            assertEquals(TEST_USERNAME, authResponse.getUsername());

            verify(jwtTokenProvider).getUsernameFromToken(TEST_REFRESH_TOKEN);
            verify(userService).loadUserByUsername(TEST_USERNAME);
            verify(jwtTokenProvider).refreshAccessToken(TEST_REFRESH_TOKEN, mockUserDetails);
            verify(jwtTokenProvider).generateRefreshToken(mockUserDetails);
        }

        @Test
        @DisplayName("Refresh token with invalid refresh token should propagate exception")
        void refreshToken_InvalidRefreshToken_ThrowsException() {
            // Given
            TokenRefreshDTO refreshDTO = new TokenRefreshDTO("invalid.refresh.token");

            when(jwtTokenProvider.getUsernameFromToken("invalid.refresh.token")).thenReturn(TEST_USERNAME);
            when(userService.loadUserByUsername(TEST_USERNAME)).thenReturn(mock(UserDetails.class));
            when(jwtTokenProvider.refreshAccessToken("invalid.refresh.token", any(UserDetails.class)))
                    .thenReturn(null);

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.refreshToken(refreshDTO)
            );
            
            assertEquals("Invalid or expired refresh token", exception.getMessage());
            verify(jwtTokenProvider).getUsernameFromToken("invalid.refresh.token");
            verify(userService).loadUserByUsername(TEST_USERNAME);
            verify(jwtTokenProvider).refreshAccessToken("invalid.refresh.token", any(UserDetails.class));
        }

        @Test
        @DisplayName("Refresh token with expired refresh token should propagate exception")
        void refreshToken_ExpiredRefreshToken_ThrowsException() {
            // Given
            TokenRefreshDTO refreshDTO = new TokenRefreshDTO(TEST_REFRESH_TOKEN);

            when(jwtTokenProvider.getUsernameFromToken(TEST_REFRESH_TOKEN))
                    .thenThrow(new ExpiredJwtException(null, null, "Token expired"));

            // When & Then
            ExpiredJwtException exception = assertThrows(
                    ExpiredJwtException.class,
                    () -> authenticationController.refreshToken(refreshDTO)
            );
            
            verify(jwtTokenProvider).getUsernameFromToken(TEST_REFRESH_TOKEN);
            verifyNoInteractions(userService);
        }
    }

    @Nested
    @DisplayName("Token Validation Endpoint Tests")
    class TokenValidationTests {

        @Test
        @DisplayName("Validate token with valid token should return true")
        void validateToken_ValidToken_ReturnsTrue() {
            // Given
            when(jwtTokenProvider.validateToken(TEST_ACCESS_TOKEN)).thenReturn(true);

            // When
            ResponseEntity<SuccessResponse<Boolean>> response = 
                    authenticationController.validateToken(TEST_ACCESS_TOKEN);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Boolean> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Token is valid", successResponse.getMessage());
            assertTrue(successResponse.getData());

            verify(jwtTokenProvider).validateToken(TEST_ACCESS_TOKEN);
        }

        @Test
        @DisplayName("Validate token with invalid token should return false")
        void validateToken_InvalidToken_ReturnsFalse() {
            // Given
            when(jwtTokenProvider.validateToken("invalid.token")).thenReturn(false);

            // When
            ResponseEntity<SuccessResponse<Boolean>> response = 
                    authenticationController.validateToken("invalid.token");

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Boolean> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Token is invalid", successResponse.getMessage());
            assertFalse(successResponse.getData());

            verify(jwtTokenProvider).validateToken("invalid.token");
        }

        @Test
        @DisplayName("Validate token with malformed token should return false")
        void validateToken_MalformedToken_ReturnsFalse() {
            // Given
            when(jwtTokenProvider.validateToken("malformed.token"))
                    .thenThrow(new MalformedJwtException("Malformed token"));

            // When
            ResponseEntity<SuccessResponse<Boolean>> response = 
                    authenticationController.validateToken("malformed.token");

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Boolean> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Token is invalid", successResponse.getMessage());
            assertFalse(successResponse.getData());

            verify(jwtTokenProvider).validateToken("malformed.token");
        }
    }

    @Nested
    @DisplayName("Token Info Endpoint Tests")
    class TokenInfoTests {

        @Test
        @DisplayName("Get token info with valid token should return token information")
        void getTokenInfo_ValidToken_ReturnsTokenInfo() {
            // Given
            when(jwtTokenProvider.validateToken(TEST_ACCESS_TOKEN)).thenReturn(true);
            when(jwtTokenProvider.getUsernameFromToken(TEST_ACCESS_TOKEN)).thenReturn(TEST_USERNAME);
            when(jwtTokenProvider.getRemainingTime(TEST_ACCESS_TOKEN)).thenReturn(TEST_ACCESS_TOKEN_REMAINING_TIME);
            when(jwtTokenProvider.isRefreshToken(TEST_ACCESS_TOKEN)).thenReturn(false);

            // When
            ResponseEntity<SuccessResponse<AuthenticationController.TokenInfoDTO>> response = 
                    authenticationController.getTokenInfo(TEST_ACCESS_TOKEN);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<AuthenticationController.TokenInfoDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Token information retrieved", successResponse.getMessage());
            
            AuthenticationController.TokenInfoDTO tokenInfo = successResponse.getData();
            assertNotNull(tokenInfo);
            assertEquals(TEST_USERNAME, tokenInfo.getUsername());
            assertEquals(TEST_ACCESS_TOKEN_REMAINING_TIME, tokenInfo.getRemainingTime());
            assertFalse(tokenInfo.isRefreshToken());

            verify(jwtTokenProvider).validateToken(TEST_ACCESS_TOKEN);
            verify(jwtTokenProvider).getUsernameFromToken(TEST_ACCESS_TOKEN);
            verify(jwtTokenProvider).getRemainingTime(TEST_ACCESS_TOKEN);
            verify(jwtTokenProvider).isRefreshToken(TEST_ACCESS_TOKEN);
        }

        @Test
        @DisplayName("Get token info with invalid token should propagate exception")
        void getTokenInfo_InvalidToken_ThrowsException() {
            // Given
            when(jwtTokenProvider.validateToken("invalid.token")).thenReturn(false);

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.getTokenInfo("invalid.token")
            );
            
            assertEquals("Invalid token", exception.getMessage());
            verify(jwtTokenProvider).validateToken("invalid.token");
            verify(jwtTokenProvider, never()).getUsernameFromToken(anyString());
            verify(jwtTokenProvider, never()).getRemainingTime(anyString());
            verify(jwtTokenProvider, never()).isRefreshToken(anyString());
        }

        @Test
        @DisplayName("Get token info with refresh token should identify as refresh token")
        void getTokenInfo_RefreshToken_IdentifiesAsRefreshToken() {
            // Given
            when(jwtTokenProvider.validateToken(TEST_REFRESH_TOKEN)).thenReturn(true);
            when(jwtTokenProvider.getUsernameFromToken(TEST_REFRESH_TOKEN)).thenReturn(TEST_USERNAME);
            when(jwtTokenProvider.getRemainingTime(TEST_REFRESH_TOKEN)).thenReturn(TEST_REFRESH_TOKEN_REMAINING_TIME);
            when(jwtTokenProvider.isRefreshToken(TEST_REFRESH_TOKEN)).thenReturn(true);

            // When
            ResponseEntity<SuccessResponse<AuthenticationController.TokenInfoDTO>> response = 
                    authenticationController.getTokenInfo(TEST_REFRESH_TOKEN);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<AuthenticationController.TokenInfoDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            AuthenticationController.TokenInfoDTO tokenInfo = successResponse.getData();
            assertNotNull(tokenInfo);
            assertTrue(tokenInfo.isRefreshToken());

            verify(jwtTokenProvider).validateToken(TEST_REFRESH_TOKEN);
            verify(jwtTokenProvider).isRefreshToken(TEST_REFRESH_TOKEN);
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Registration with null optional fields should still succeed")
        void register_NullOptionalFields_ReturnsSuccessResponse() {
            // Given
            UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                    TEST_USERNAME,
                    TEST_EMAIL,
                    TEST_PASSWORD,
                    null, // firstName
                    null  // lastName
            );

            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .firstName(null)
                    .lastName(null)
                    .isActive(true)
                    .build();

            UserDetails mockUserDetails = org.springframework.security.core.userdetails.User
                    .withUsername(TEST_USERNAME)
                    .password("hashedPassword")
                    .authorities("ROLE_USER")
                    .build();

            when(userService.registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, null, null))
                    .thenReturn(mockUser);
            when(userService.loadUserByUsername(TEST_USERNAME)).thenReturn(mockUserDetails);
            when(jwtTokenProvider.generateToken(mockUserDetails)).thenReturn(TEST_ACCESS_TOKEN);
            when(jwtTokenProvider.generateRefreshToken(mockUserDetails)).thenReturn(TEST_REFRESH_TOKEN);
            when(jwtTokenProvider.getRemainingTime(TEST_ACCESS_TOKEN)).thenReturn(TEST_ACCESS_TOKEN_REMAINING_TIME);
            when(jwtTokenProvider.getRemainingTime(TEST_REFRESH_TOKEN)).thenReturn(TEST_REFRESH_TOKEN_REMAINING_TIME);

            // When
            ResponseEntity<SuccessResponse<AuthResponseDTO>> response = 
                    authenticationController.register(registrationDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            
            SuccessResponse<AuthResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            AuthResponseDTO authResponse = successResponse.getData();
            assertNotNull(authResponse);
            assertNull(authResponse.getFirstName());
            assertNull(authResponse.getLastName());

            verify(userService).registerUser(TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, null, null);
        }

        @Test
        @DisplayName("Login with empty password should propagate exception")
        void login_EmptyPassword_ThrowsException() {
            // Given
            LoginDTO loginDTO = new LoginDTO(TEST_USERNAME, "");

            when(userService.authenticateUser(TEST_USERNAME, ""))
                    .thenThrow(new IllegalArgumentException("Invalid password"));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.login(loginDTO)
            );
            
            assertEquals("Invalid password", exception.getMessage());
            verify(userService).authenticateUser(TEST_USERNAME, "");
        }

        @Test
        @DisplayName("Validate token with empty token should return false")
        void validateToken_EmptyToken_ReturnsFalse() {
            // Given
            when(jwtTokenProvider.validateToken("")).thenReturn(false);

            // When
            ResponseEntity<SuccessResponse<Boolean>> response = 
                    authenticationController.validateToken("");

            // Then
            assertNotNull(response);
            
            SuccessResponse<Boolean> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertFalse(successResponse.getData());

            verify(jwtTokenProvider).validateToken("");
        }

        @Test
        @DisplayName("Refresh token with null refresh token should propagate exception")
        void refreshToken_NullRefreshToken_ThrowsException() {
            // Given
            TokenRefreshDTO refreshDTO = new TokenRefreshDTO(null);

            when(jwtTokenProvider.getUsernameFromToken(null))
                    .thenThrow(new IllegalArgumentException("JWT String argument cannot be null or empty"));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> authenticationController.refreshToken(refreshDTO)
            );
            
            verify(jwtTokenProvider).getUsernameFromToken(null);
        }
    }
}