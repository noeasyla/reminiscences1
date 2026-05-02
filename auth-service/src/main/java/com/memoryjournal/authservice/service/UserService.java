package com.memoryjournal.authservice.service;

import com.memoryjournal.authservice.model.User;
import com.memoryjournal.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;

/**
 * Service for user management and authentication.
 * Implements Spring Security's UserDetailsService for JWT authentication.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Load user by username for Spring Security authentication.
     *
     * @param username the username identifying the user whose data is required
     * @return UserDetails containing user information
     * @throws UsernameNotFoundException if the user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            log.warn("User not found with username: {}", username);
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        
        User user = userOptional.get();
        
        if (!user.isActive()) {
            log.warn("User account is inactive: {}", username);
            throw new UsernameNotFoundException("User account is inactive: " + username);
        }
        
        return createUserDetails(user);
    }

    /**
     * Load user by email for authentication.
     *
     * @param email the email identifying the user
     * @return UserDetails containing user information
     * @throws UsernameNotFoundException if the user is not found
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isEmpty()) {
            log.warn("User not found with email: {}", email);
            throw new UsernameNotFoundException("User not found with email: " + email);
        }
        
        User user = userOptional.get();
        
        if (!user.isActive()) {
            log.warn("User account is inactive: {}", email);
            throw new UsernameNotFoundException("User account is inactive: " + email);
        }
        
        return createUserDetails(user);
    }

    /**
     * Create Spring Security UserDetails from User entity.
     *
     * @param user the User entity
     * @return UserDetails for Spring Security
     */
    private UserDetails createUserDetails(User user) {
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                user.isActive(),
                true, // account non-expired
                true, // credentials non-expired
                true, // account non-locked
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

    /**
     * Register a new user.
     *
     * @param username the username
     * @param email the email
     * @param password the plain text password
     * @param firstName the first name (optional)
     * @param lastName the last name (optional)
     * @return the created User entity
     * @throws IllegalArgumentException if username or email already exists
     */
    @Transactional
    public User registerUser(String username, String email, String password, 
                            String firstName, String lastName) {
        // Check if username already exists
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
        
        // Create and save user
        User user = User.builder()
                .username(username)
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .isActive(true)
                .build();
        
        // Set password (this will encrypt it with bcrypt)
        user.setPassword(password);
        
        return userRepository.save(user);
    }

    /**
     * Authenticate a user with username and password.
     *
     * @param username the username
     * @param password the plain text password
     * @return the authenticated User entity
     * @throws UsernameNotFoundException if user not found
     * @throws IllegalArgumentException if password is incorrect
     */
    @Transactional(readOnly = true)
    public User authenticateUser(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        
        User user = userOptional.get();
        
        if (!user.isActive()) {
            throw new IllegalArgumentException("User account is inactive");
        }
        
        if (!user.verifyPassword(password)) {
            throw new IllegalArgumentException("Invalid password");
        }
        
        return user;
    }

    /**
     * Find user by username.
     *
     * @param username the username
     * @return Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Find user by email.
     *
     * @param email the email
     * @return Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Check if username exists.
     *
     * @param username the username
     * @return true if username exists
     */
    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Check if email exists.
     *
     * @param email the email
     * @return true if email exists
     */
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Update user profile information.
     *
     * @param username the username
     * @param firstName the new first name (null to keep current)
     * @param lastName the new last name (null to keep current)
     * @param email the new email (null to keep current)
     * @return the updated User entity
     * @throws UsernameNotFoundException if user not found
     * @throws IllegalArgumentException if new email already exists
     */
    @Transactional
    public User updateProfile(String username, String firstName, String lastName, String email) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        if (firstName != null) {
            user.setFirstName(firstName);
        }
        
        if (lastName != null) {
            user.setLastName(lastName);
        }
        
        if (email != null && !email.equals(user.getEmail())) {
            if (userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email already exists: " + email);
            }
            user.setEmail(email);
        }
        
        return userRepository.save(user);
    }

    /**
     * Update user password.
     *
     * @param username the username
     * @param currentPassword the current plain text password
     * @param newPassword the new plain text password
     * @return the updated User entity
     * @throws UsernameNotFoundException if user not found
     * @throws IllegalArgumentException if current password is incorrect
     */
    @Transactional
    public User updatePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        if (!user.verifyPassword(currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        user.updatePassword(newPassword);
        return userRepository.save(user);
    }

    /**
     * Deactivate a user account.
     *
     * @param username the username
     * @return the deactivated User entity
     * @throws UsernameNotFoundException if user not found
     */
    @Transactional
    public User deactivateUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        user.setActive(false);
        return userRepository.save(user);
    }

    /**
     * Activate a user account.
     *
     * @param username the username
     * @return the activated User entity
     * @throws UsernameNotFoundException if user not found
     */
    @Transactional
    public User activateUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        user.setActive(true);
        return userRepository.save(user);
    }
}