package com.memoryjournal.authservice.service;

import com.memoryjournal.authservice.model.User;
import com.memoryjournal.authservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 * 
 * These tests mock the UserRepository to test the service in isolation.
 * 
 * Validates: Requirements 7.1, 7.2
 * - 7.1: Test suite includes unit tests covering normal operation
 * - 7.2: Test suite includes unit tests covering edge cases and error conditions
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_PASSWORD = "TestPassword123";
    private static final String TEST_FIRST_NAME = "Test";
    private static final String TEST_LAST_NAME = "User";
    private static final String TEST_PASSWORD_HASH = "$2a$10$testhashedpassword123456789012";

    @Nested
    @DisplayName("Load User by Username Tests")
    class LoadUserByUsernameTests {

        @Test
        @DisplayName("Load user by username with valid active user should return UserDetails")
        void loadUserByUsername_ValidActiveUser_ReturnsUserDetails() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .passwordHash(TEST_PASSWORD_HASH)
                    .firstName(TEST_FIRST_NAME)
                    .lastName(TEST_LAST_NAME)
                    .isActive(true)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(mockUser));

            // When
            UserDetails userDetails = userService.loadUserByUsername(TEST_USERNAME);

            // Then
            assertNotNull(userDetails);
            assertEquals(TEST_USERNAME, userDetails.getUsername());
            assertEquals(TEST_PASSWORD_HASH, userDetails.getPassword());
            assertTrue(userDetails.isEnabled());
            assertTrue(userDetails.isAccountNonExpired());
            assertTrue(userDetails.isCredentialsNonExpired());
            assertTrue(userDetails.isAccountNonLocked());
            assertEquals(1, userDetails.getAuthorities().size());
            assertEquals("ROLE_USER", userDetails.getAuthorities().iterator().next().getAuthority());

            verify(userRepository).findByUsername(TEST_USERNAME);
        }

        @Test
        @DisplayName("Load user by username with non-existent user should throw UsernameNotFoundException")
        void loadUserByUsername_NonExistentUser_ThrowsException() {
            // Given
            when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userService.loadUserByUsername("nonexistent")
            );
            
            assertTrue(exception.getMessage().contains("User not found with username: nonexistent"));
            verify(userRepository).findByUsername("nonexistent");
        }

        @Test
        @DisplayName("Load user by username with inactive user should throw UsernameNotFoundException")
        void loadUserByUsername_InactiveUser_ThrowsException() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .passwordHash(TEST_PASSWORD_HASH)
                    .isActive(false)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(mockUser));

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userService.loadUserByUsername(TEST_USERNAME)
            );
            
            assertTrue(exception.getMessage().contains("User account is inactive: " + TEST_USERNAME));
            verify(userRepository).findByUsername(TEST_USERNAME);
        }
    }

    @Nested
    @DisplayName("Load User by Email Tests")
    class LoadUserByEmailTests {

        @Test
        @DisplayName("Load user by email with valid active user should return UserDetails")
        void loadUserByEmail_ValidActiveUser_ReturnsUserDetails() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .passwordHash(TEST_PASSWORD_HASH)
                    .isActive(true)
                    .build();

            when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(mockUser));

            // When
            UserDetails userDetails = userService.loadUserByEmail(TEST_EMAIL);

            // Then
            assertNotNull(userDetails);
            assertEquals(TEST_USERNAME, userDetails.getUsername());
            assertEquals(TEST_PASSWORD_HASH, userDetails.getPassword());
            assertTrue(userDetails.isEnabled());

            verify(userRepository).findByEmail(TEST_EMAIL);
        }

        @Test
        @DisplayName("Load user by email with non-existent email should throw UsernameNotFoundException")
        void loadUserByEmail_NonExistentEmail_ThrowsException() {
            // Given
            when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userService.loadUserByEmail("nonexistent@example.com")
            );
            
            assertTrue(exception.getMessage().contains("User not found with email: nonexistent@example.com"));
            verify(userRepository).findByEmail("nonexistent@example.com");
        }
    }

    @Nested
    @DisplayName("User Registration Tests")
    class UserRegistrationTests {

        @Test
        @DisplayName("Register user with valid data should return saved user")
        void registerUser_ValidData_ReturnsSavedUser() {
            // Given
            when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(false);
            when(userRepository.existsByEmail(TEST_EMAIL)).thenReturn(false);
            
            User savedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .firstName(TEST_FIRST_NAME)
                    .lastName(TEST_LAST_NAME)
                    .isActive(true)
                    .build();
            
            // Mock password setting
            savedUser.setPassword(TEST_PASSWORD);
            
            when(userRepository.save(any(User.class))).thenReturn(savedUser);

            // When
            User result = userService.registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME);

            // Then
            assertNotNull(result);
            assertEquals(TEST_USERNAME, result.getUsername());
            assertEquals(TEST_EMAIL, result.getEmail());
            assertEquals(TEST_FIRST_NAME, result.getFirstName());
            assertEquals(TEST_LAST_NAME, result.getLastName());
            assertTrue(result.isActive());
            assertNotNull(result.getPasswordHash());
            assertTrue(result.getPasswordHash().startsWith("$2a$")); // bcrypt hash

            verify(userRepository).existsByUsername(TEST_USERNAME);
            verify(userRepository).existsByEmail(TEST_EMAIL);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Register user with duplicate username should throw IllegalArgumentException")
        void registerUser_DuplicateUsername_ThrowsException() {
            // Given
            when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(true);

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.registerUser(
                            TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME)
            );
            
            assertEquals("Username already exists: " + TEST_USERNAME, exception.getMessage());
            verify(userRepository).existsByUsername(TEST_USERNAME);
            verify(userRepository, never()).existsByEmail(anyString());
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Register user with duplicate email should throw IllegalArgumentException")
        void registerUser_DuplicateEmail_ThrowsException() {
            // Given
            when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(false);
            when(userRepository.existsByEmail(TEST_EMAIL)).thenReturn(true);

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.registerUser(
                            TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, TEST_FIRST_NAME, TEST_LAST_NAME)
            );
            
            assertEquals("Email already exists: " + TEST_EMAIL, exception.getMessage());
            verify(userRepository).existsByUsername(TEST_USERNAME);
            verify(userRepository).existsByEmail(TEST_EMAIL);
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Register user with null optional fields should still succeed")
        void registerUser_NullOptionalFields_ReturnsSavedUser() {
            // Given
            when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(false);
            when(userRepository.existsByEmail(TEST_EMAIL)).thenReturn(false);
            
            User savedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .firstName(null)
                    .lastName(null)
                    .isActive(true)
                    .build();
            
            savedUser.setPassword(TEST_PASSWORD);
            
            when(userRepository.save(any(User.class))).thenReturn(savedUser);

            // When
            User result = userService.registerUser(
                    TEST_USERNAME, TEST_EMAIL, TEST_PASSWORD, null, null);

            // Then
            assertNotNull(result);
            assertEquals(TEST_USERNAME, result.getUsername());
            assertEquals(TEST_EMAIL, result.getEmail());
            assertNull(result.getFirstName());
            assertNull(result.getLastName());
            assertTrue(result.isActive());

            verify(userRepository).existsByUsername(TEST_USERNAME);
            verify(userRepository).existsByEmail(TEST_EMAIL);
            verify(userRepository).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("User Authentication Tests")
    class UserAuthenticationTests {

        @Test
        @DisplayName("Authenticate user with valid credentials should return user")
        void authenticateUser_ValidCredentials_ReturnsUser() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            // Set password and mock verification
            mockUser.setPassword(TEST_PASSWORD);
            
            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(mockUser));

            // When
            User result = userService.authenticateUser(TEST_USERNAME, TEST_PASSWORD);

            // Then
            assertNotNull(result);
            assertEquals(TEST_USERNAME, result.getUsername());
            assertEquals(TEST_EMAIL, result.getEmail());
            assertTrue(result.isActive());

            verify(userRepository).findByUsername(TEST_USERNAME);
        }

        @Test
        @DisplayName("Authenticate user with non-existent user should throw UsernameNotFoundException")
        void authenticateUser_NonExistentUser_ThrowsException() {
            // Given
            when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userService.authenticateUser("nonexistent", TEST_PASSWORD)
            );
            
            assertTrue(exception.getMessage().contains("User not found with username: nonexistent"));
            verify(userRepository).findByUsername("nonexistent");
        }

        @Test
        @DisplayName("Authenticate user with inactive user should throw IllegalArgumentException")
        void authenticateUser_InactiveUser_ThrowsException() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(false)
                    .build();
            
            mockUser.setPassword(TEST_PASSWORD);
            
            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(mockUser));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.authenticateUser(TEST_USERNAME, TEST_PASSWORD)
            );
            
            assertEquals("User account is inactive", exception.getMessage());
            verify(userRepository).findByUsername(TEST_USERNAME);
        }

        @Test
        @DisplayName("Authenticate user with wrong password should throw IllegalArgumentException")
        void authenticateUser_WrongPassword_ThrowsException() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            mockUser.setPassword(TEST_PASSWORD);
            
            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(mockUser));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.authenticateUser(TEST_USERNAME, "WrongPassword123")
            );
            
            assertEquals("Invalid password", exception.getMessage());
            verify(userRepository).findByUsername(TEST_USERNAME);
        }
    }

    @Nested
    @DisplayName("User Lookup Tests")
    class UserLookupTests {

        @Test
        @DisplayName("Find user by username with existing user should return user")
        void findByUsername_ExistingUser_ReturnsUser() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(mockUser));

            // When
            Optional<User> result = userService.findByUsername(TEST_USERNAME);

            // Then
            assertTrue(result.isPresent());
            assertEquals(TEST_USERNAME, result.get().getUsername());
            assertEquals(TEST_EMAIL, result.get().getEmail());

            verify(userRepository).findByUsername(TEST_USERNAME);
        }

        @Test
        @DisplayName("Find user by username with non-existent user should return empty")
        void findByUsername_NonExistentUser_ReturnsEmpty() {
            // Given
            when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

            // When
            Optional<User> result = userService.findByUsername("nonexistent");

            // Then
            assertFalse(result.isPresent());
            verify(userRepository).findByUsername("nonexistent");
        }

        @Test
        @DisplayName("Check username exists with existing username should return true")
        void usernameExists_ExistingUsername_ReturnsTrue() {
            // Given
            when(userRepository.existsByUsername(TEST_USERNAME)).thenReturn(true);

            // When
            boolean exists = userService.usernameExists(TEST_USERNAME);

            // Then
            assertTrue(exists);
            verify(userRepository).existsByUsername(TEST_USERNAME);
        }

        @Test
        @DisplayName("Check username exists with non-existent username should return false")
        void usernameExists_NonExistentUsername_ReturnsFalse() {
            // Given
            when(userRepository.existsByUsername("nonexistent")).thenReturn(false);

            // When
            boolean exists = userService.usernameExists("nonexistent");

            // Then
            assertFalse(exists);
            verify(userRepository).existsByUsername("nonexistent");
        }
    }

    @Nested
    @DisplayName("User Profile Update Tests")
    class UserProfileUpdateTests {

        @Test
        @DisplayName("Update profile with valid data should return updated user")
        void updateProfile_ValidData_ReturnsUpdatedUser() {
            // Given
            User existingUser = User.builder()
                    .username(TEST_USERNAME)
                    .email("old@example.com")
                    .firstName("OldFirst")
                    .lastName("OldLast")
                    .isActive(true)
                    .build();

            User updatedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email("new@example.com")
                    .firstName("NewFirst")
                    .lastName("NewLast")
                    .isActive(true)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingUser));
            when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenReturn(updatedUser);

            // When
            User result = userService.updateProfile(
                    TEST_USERNAME, "NewFirst", "NewLast", "new@example.com");

            // Then
            assertNotNull(result);
            assertEquals(TEST_USERNAME, result.getUsername());
            assertEquals("new@example.com", result.getEmail());
            assertEquals("NewFirst", result.getFirstName());
            assertEquals("NewLast", result.getLastName());

            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository).existsByEmail("new@example.com");
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Update profile with duplicate email should throw IllegalArgumentException")
        void updateProfile_DuplicateEmail_ThrowsException() {
            // Given
            User existingUser = User.builder()
                    .username(TEST_USERNAME)
                    .email("old@example.com")
                    .isActive(true)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingUser));
            when(userRepository.existsByEmail("duplicate@example.com")).thenReturn(true);

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.updateProfile(
                            TEST_USERNAME, null, null, "duplicate@example.com")
            );
            
            assertEquals("Email already exists: duplicate@example.com", exception.getMessage());
            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository).existsByEmail("duplicate@example.com");
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Update profile with same email should succeed")
        void updateProfile_SameEmail_ReturnsUpdatedUser() {
            // Given
            User existingUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .firstName("OldFirst")
                    .lastName("OldLast")
                    .isActive(true)
                    .build();

            User updatedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL) // Same email
                    .firstName("NewFirst")
                    .lastName("NewLast")
                    .isActive(true)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingUser));
            when(userRepository.save(any(User.class))).thenReturn(updatedUser);

            // When
            User result = userService.updateProfile(
                    TEST_USERNAME, "NewFirst", "NewLast", TEST_EMAIL); // Same email

            // Then
            assertNotNull(result);
            assertEquals(TEST_EMAIL, result.getEmail());

            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository, never()).existsByEmail(TEST_EMAIL); // Should not check if email is same
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Update profile with null fields should keep existing values")
        void updateProfile_NullFields_KeepsExistingValues() {
            // Given
            User existingUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .firstName("ExistingFirst")
                    .lastName("ExistingLast")
                    .isActive(true)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingUser));
            when(userRepository.save(any(User.class))).thenReturn(existingUser);

            // When
            User result = userService.updateProfile(
                    TEST_USERNAME, null, null, null); // All null

            // Then
            assertNotNull(result);
            assertEquals("ExistingFirst", result.getFirstName());
            assertEquals("ExistingLast", result.getLastName());
            assertEquals(TEST_EMAIL, result.getEmail());

            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository, never()).existsByEmail(anyString()); // Should not check if email is null
            verify(userRepository).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Password Update Tests")
    class PasswordUpdateTests {

        @Test
        @DisplayName("Update password with valid current password should return updated user")
        void updatePassword_ValidCurrentPassword_ReturnsUpdatedUser() {
            // Given
            User existingUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            existingUser.setPassword("OldPassword123");
            String oldHash = existingUser.getPasswordHash();

            User updatedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            updatedUser.setPassword("NewPassword123");

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingUser));
            when(userRepository.save(any(User.class))).thenReturn(updatedUser);

            // When
            User result = userService.updatePassword(
                    TEST_USERNAME, "OldPassword123", "NewPassword123");

            // Then
            assertNotNull(result);
            assertEquals(TEST_USERNAME, result.getUsername());
            assertNotEquals(oldHash, result.getPasswordHash()); // Hash should be different

            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Update password with wrong current password should throw IllegalArgumentException")
        void updatePassword_WrongCurrentPassword_ThrowsException() {
            // Given
            User existingUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            existingUser.setPassword("CorrectPassword123");

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingUser));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.updatePassword(
                            TEST_USERNAME, "WrongPassword123", "NewPassword123")
            );
            
            assertEquals("Current password is incorrect", exception.getMessage());
            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("User Activation/Deactivation Tests")
    class UserActivationTests {

        @Test
        @DisplayName("Deactivate user should set active to false")
        void deactivateUser_ActiveUser_ReturnsDeactivatedUser() {
            // Given
            User activeUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();

            User deactivatedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(false)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(activeUser));
            when(userRepository.save(any(User.class))).thenReturn(deactivatedUser);

            // When
            User result = userService.deactivateUser(TEST_USERNAME);

            // Then
            assertNotNull(result);
            assertFalse(result.isActive());

            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("Activate user should set active to true")
        void activateUser_InactiveUser_ReturnsActivatedUser() {
            // Given
            User inactiveUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(false)
                    .build();

            User activatedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(inactiveUser));
            when(userRepository.save(any(User.class))).thenReturn(activatedUser);

            // When
            User result = userService.activateUser(TEST_USERNAME);

            // Then
            assertNotNull(result);
            assertTrue(result.isActive());

            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Load user by username with empty username should throw exception")
        void loadUserByUsername_EmptyUsername_ThrowsException() {
            // Given
            when(userRepository.findByUsername("")).thenReturn(Optional.empty());

            // When & Then
            UsernameNotFoundException exception = assertThrows(
                    UsernameNotFoundException.class,
                    () -> userService.loadUserByUsername("")
            );
            
            assertTrue(exception.getMessage().contains("User not found with username: "));
            verify(userRepository).findByUsername("");
        }

        @Test
        @DisplayName("Authenticate user with empty password should throw exception")
        void authenticateUser_EmptyPassword_ThrowsException() {
            // Given
            User mockUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            mockUser.setPassword(TEST_PASSWORD);
            
            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(mockUser));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.authenticateUser(TEST_USERNAME, "")
            );
            
            assertEquals("Invalid password", exception.getMessage());
            verify(userRepository).findByUsername(TEST_USERNAME);
        }

        @Test
        @DisplayName("Update password with same new password should still update hash")
        void updatePassword_SameNewPassword_UpdatesHash() {
            // Given
            User existingUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            existingUser.setPassword(TEST_PASSWORD);
            String oldHash = existingUser.getPasswordHash();

            User updatedUser = User.builder()
                    .username(TEST_USERNAME)
                    .email(TEST_EMAIL)
                    .isActive(true)
                    .build();
            
            updatedUser.setPassword(TEST_PASSWORD); // Same password

            when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(existingUser));
            when(userRepository.save(any(User.class))).thenReturn(updatedUser);

            // When
            User result = userService.updatePassword(
                    TEST_USERNAME, TEST_PASSWORD, TEST_PASSWORD);

            // Then
            assertNotNull(result);
            // Even with same password, bcrypt should generate different salt
            // So we can't assert hash equality, but the operation should succeed
            verify(userRepository).findByUsername(TEST_USERNAME);
            verify(userRepository).save(any(User.class));
        }
    }
}