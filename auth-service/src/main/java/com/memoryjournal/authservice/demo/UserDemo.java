package com.memoryjournal.authservice.demo;

import com.memoryjournal.authservice.model.User;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Demonstration of the User domain model functionality.
 * This class shows how the User entity and bcrypt password encryption work.
 */
public class UserDemo {

    public static void main(String[] args) {
        System.out.println("=== User Domain Model Demonstration ===\n");

        // 1. Create a new user
        System.out.println("1. Creating a new user...");
        User user = User.builder()
                .username("demo_user")
                .email("demo@example.com")
                .firstName("Demo")
                .lastName("User")
                .isActive(true)
                .build();

        // 2. Set password with bcrypt encryption
        System.out.println("2. Setting password with bcrypt encryption...");
        String plainPassword = "SecurePassword123!";
        user.setPassword(plainPassword);

        System.out.println("   Username: " + user.getUsername());
        System.out.println("   Email: " + user.getEmail());
        System.out.println("   Password Hash: " + user.getPasswordHash().substring(0, 30) + "...");
        System.out.println("   Hash starts with bcrypt prefix ($2a$): " + 
                          user.getPasswordHash().startsWith("$2a$"));
        System.out.println("   Is Active: " + user.isActive());

        // 3. Verify password
        System.out.println("\n3. Verifying password...");
        boolean correctPassword = user.verifyPassword("SecurePassword123!");
        boolean wrongPassword = user.verifyPassword("WrongPassword");
        
        System.out.println("   Correct password verification: " + correctPassword);
        System.out.println("   Wrong password verification: " + wrongPassword);

        // 4. Update password
        System.out.println("\n4. Updating password...");
        String oldHash = user.getPasswordHash();
        user.updatePassword("NewSecurePassword456!");
        String newHash = user.getPasswordHash();
        
        System.out.println("   Old hash: " + oldHash.substring(0, 30) + "...");
        System.out.println("   New hash: " + newHash.substring(0, 30) + "...");
        System.out.println("   Hashes are different: " + !oldHash.equals(newHash));
        
        boolean oldPasswordWorks = user.verifyPassword("SecurePassword123!");
        boolean newPasswordWorks = user.verifyPassword("NewSecurePassword456!");
        System.out.println("   Old password still works: " + oldPasswordWorks);
        System.out.println("   New password works: " + newPasswordWorks);

        // 5. Demonstrate JPA annotations
        System.out.println("\n5. JPA Annotations Summary:");
        System.out.println("   - @Entity: Marks as JPA entity");
        System.out.println("   - @Table(name = \"users\"): Maps to 'users' table");
        System.out.println("   - @Id @GeneratedValue(strategy = GenerationType.UUID): UUID primary key");
        System.out.println("   - @Column annotations: Define column properties");
        System.out.println("   - @CreationTimestamp: Auto-set creation timestamp");
        System.out.println("   - @UpdateTimestamp: Auto-update modification timestamp");
        System.out.println("   - Unique constraints: username and email are unique");

        // 6. Show repository interface methods
        System.out.println("\n6. UserRepository Interface Methods:");
        System.out.println("   - findByUsername(String username)");
        System.out.println("   - findByEmail(String email)");
        System.out.println("   - existsByUsername(String username)");
        System.out.println("   - existsByEmail(String email)");
        System.out.println("   - findByUsernameOrEmail(String username, String email)");
        System.out.println("   - All standard JpaRepository methods (save, findById, findAll, etc.)");

        System.out.println("\n=== Demonstration Complete ===");
        System.out.println("\nThe User domain model implements:");
        System.out.println("✓ JPA annotations for database mapping");
        System.out.println("✓ UUID primary key generation");
        System.out.println("✓ Bcrypt password encryption (Requirements 1.1, 1.5)");
        System.out.println("✓ Automatic timestamp management");
        System.out.println("✓ Unique constraints on username and email (Requirement 11.1)");
        System.out.println("✓ Spring Data JPA repository with custom query methods");
    }
}