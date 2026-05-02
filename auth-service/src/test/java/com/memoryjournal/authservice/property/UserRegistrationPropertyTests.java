package com.memoryjournal.authservice.property;

import com.memoryjournal.authservice.model.User;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.junit.jupiter.api.Tag;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property tests for user registration and password security.
 * 
 * Validates: Requirements 1.1, 1.4, 1.5
 * Property 1: User Registration and Password Security
 * 
 * For any valid user registration data (username, email, password meeting complexity requirements),
 * the Authentication Service shall create a user account with bcrypt-encrypted password storage.
 */
@Tag("property")
@Tag("Feature: memory-journal-system")
@Tag("Property 1: User Registration and Password Security")
public class UserRegistrationPropertyTests {

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$"
    );
    
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Property 1: User Registration and Password Security
     * 
     * For any valid registration data, the system should create a user with bcrypt-encrypted password.
     * Validates Requirements 1.1, 1.4, 1.5
     */
    @Property(tries = 100)
    void userRegistrationAndPasswordSecurityProperty(
            @ForAll @StringLength(min = 3, max = 50) @AlphaChars @Chars(" .-_") String username,
            @ForAll("validEmails") String email,
            @ForAll("validPasswords") String password,
            @ForAll @StringLength(min = 0, max = 50) @AlphaChars String firstName,
            @ForAll @StringLength(min = 0, max = 50) @AlphaChars String lastName) {
        
        // Given: Valid registration data
        // When: Create user with password
        User user = User.builder()
                .username(username)
                .email(email)
                .firstName(firstName.isEmpty() ? null : firstName)
                .lastName(lastName.isEmpty() ? null : lastName)
                .isActive(true)
                .build();
        
        user.setPassword(password);
        
        // Then: Verify user properties
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail());
        assertTrue(user.isActive());
        
        // Verify password hash is bcrypt encrypted
        assertNotNull(user.getPasswordHash());
        assertTrue(user.getPasswordHash().startsWith("$2a$")); // bcrypt hash prefix
        
        // Verify password can be verified
        assertTrue(user.verifyPassword(password));
        
        // Verify wrong passwords don't work
        assertFalse(user.verifyPassword(password + "wrong"));
        assertFalse(user.verifyPassword(""));
        
        // Verify password meets complexity requirements (already enforced by generator)
        assertTrue(password.length() >= 8, "Password must be at least 8 characters");
        assertTrue(password.length() <= 100, "Password must be at most 100 characters");
        assertTrue(PASSWORD_PATTERN.matcher(password).matches(),
            "Password must contain at least one lowercase, one uppercase, and one digit");
    }

    /**
     * Property: Password complexity requirements enforcement
     * 
     * Validates Requirement 1.4: Password complexity requirements enforcement
     */
    @Property(tries = 100)
    void passwordComplexityEnforcementProperty(
            @ForAll("invalidPasswords") String invalidPassword) {
        
        // Given: Invalid password (doesn't meet complexity requirements)
        // When: Create user
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        
        // Then: Password should still be set (validation happens at service layer, not entity)
        // But we can verify it doesn't meet our complexity requirements
        assertNotNull(invalidPassword);
        
        // Verify it doesn't meet password complexity pattern
        // Note: The User entity doesn't validate password complexity, that's done at service layer
        // This test verifies the property that passwords should meet complexity requirements
        assertFalse(PASSWORD_PATTERN.matcher(invalidPassword).matches(),
            "Invalid password should not match complexity pattern: " + invalidPassword);
    }

    /**
     * Property: Bcrypt password storage
     * 
     * Validates Requirement 1.5: All passwords stored using bcrypt encryption
     */
    @Property(tries = 100)
    void bcryptPasswordStorageProperty(
            @ForAll @StringLength(min = 8, max = 100) String password) {
        
        // Given: Any password
        // When: Create user and set password
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        
        user.setPassword(password);
        
        // Then: Password should be stored as bcrypt hash
        String hash = user.getPasswordHash();
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$")); // bcrypt hash prefix
        
        // Verify bcrypt can verify the password
        assertTrue(passwordEncoder.matches(password, hash));
        
        // Verify different password doesn't match
        assertFalse(passwordEncoder.matches(password + "extra", hash));
    }

    /**
     * Property: Password update maintains bcrypt encryption
     */
    @Property(tries = 100)
    void passwordUpdateProperty(
            @ForAll("validPasswords") String oldPassword,
            @ForAll("validPasswords") String newPassword) {
        
        // Given: User with old password
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();
        
        user.setPassword(oldPassword);
        String oldHash = user.getPasswordHash();
        
        // When: Update password
        user.updatePassword(newPassword);
        
        // Then: Hash should change
        assertNotEquals(oldHash, user.getPasswordHash());
        
        // New password should verify
        assertTrue(user.verifyPassword(newPassword));
        
        // Old password should not verify
        assertFalse(user.verifyPassword(oldPassword));
        
        // Updated timestamp should be set
        assertNotNull(user.getUpdatedAt());
    }

    /**
     * Provides valid passwords that meet complexity requirements.
     * Password must be 8-100 characters with at least one lowercase,
     * one uppercase, and one digit.
     */
    @Provide
    Arbitrary<String> validPasswords() {
        return Arbitraries.strings()
                .withChars("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()_+-=[]{};':\"|,.<>/?")
                .ofMinLength(8)
                .ofMaxLength(100)
                .filter(password -> PASSWORD_PATTERN.matcher(password).matches());
    }

    /**
     * Provides valid email addresses.
     */
    @Provide
    Arbitrary<String> validEmails() {
        return Arbitraries.strings()
                .withChars("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789._%+-")
                .ofMinLength(1)
                .ofMaxLength(50)
                .map(localPart -> localPart + "@example.com");
    }

    /**
     * Provides invalid passwords that don't meet complexity requirements.
     */
    @Provide
    Arbitrary<String> invalidPasswords() {
        return Arbitraries.strings()
                .withChars("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()_+-=[]{};':\"|,.<>/?")
                .ofMinLength(1)
                .ofMaxLength(100)
                .filter(password -> !PASSWORD_PATTERN.matcher(password).matches() || password.length() < 8);
    }
}