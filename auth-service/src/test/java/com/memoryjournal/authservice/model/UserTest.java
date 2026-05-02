package com.memoryjournal.authservice.model;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserCreation() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .firstName("Test")
                .lastName("User")
                .isActive(true)
                .build();

        // When
        user.setPassword("Password123!");

        // Then
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("Test", user.getFirstName());
        assertEquals("User", user.getLastName());
        assertTrue(user.isActive());
        assertNotNull(user.getPasswordHash());
        assertTrue(user.getPasswordHash().startsWith("$2a$")); // bcrypt hash prefix
    }

    @Test
    void testPasswordVerification() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();

        String plainPassword = "SecurePassword123!";
        user.setPassword(plainPassword);

        // When & Then
        assertTrue(user.verifyPassword(plainPassword), "Password should verify successfully");
        assertFalse(user.verifyPassword("WrongPassword"), "Wrong password should not verify");
        assertFalse(user.verifyPassword(""), "Empty password should not verify");
        assertFalse(user.verifyPassword(null), "Null password should not verify");
    }

    @Test
    void testPasswordUpdate() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();

        String oldPassword = "OldPassword123!";
        user.setPassword(oldPassword);
        String oldHash = user.getPasswordHash();

        // When
        String newPassword = "NewPassword456!";
        user.updatePassword(newPassword);

        // Then
        assertNotEquals(oldHash, user.getPasswordHash(), "Password hash should change after update");
        assertTrue(user.verifyPassword(newPassword), "New password should verify");
        assertFalse(user.verifyPassword(oldPassword), "Old password should not verify after update");
        assertNotNull(user.getUpdatedAt(), "Updated timestamp should be set");
    }

    @Test
    void testUserEquality() {
        // Given
        UUID userId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        User user1 = User.builder()
                .id(userId)
                .username("user1")
                .email("user1@example.com")
                .passwordHash("hash1")
                .createdAt(now)
                .updatedAt(now)
                .isActive(true)
                .build();

        User user2 = User.builder()
                .id(userId)
                .username("user2") // Different username
                .email("user2@example.com") // Different email
                .passwordHash("hash2") // Different hash
                .createdAt(now)
                .updatedAt(now)
                .isActive(false) // Different active status
                .build();

        // When & Then
        assertEquals(user1, user2, "Users with same ID should be equal");
        assertEquals(user1.hashCode(), user2.hashCode(), "Users with same ID should have same hash code");
    }

    @Test
    void testUserInequality() {
        // Given
        User user1 = User.builder()
                .id(UUID.randomUUID())
                .username("user1")
                .email("user1@example.com")
                .build();

        User user2 = User.builder()
                .id(UUID.randomUUID()) // Different ID
                .username("user1") // Same username
                .email("user1@example.com") // Same email
                .build();

        // When & Then
        assertNotEquals(user1, user2, "Users with different IDs should not be equal");
    }

    @Test
    void testBcryptStrength() {
        // Given
        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .build();

        // When
        user.setPassword("Password123!");

        // Then
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches("Password123!", user.getPasswordHash()),
                "BCrypt should correctly hash and verify passwords");
    }
}