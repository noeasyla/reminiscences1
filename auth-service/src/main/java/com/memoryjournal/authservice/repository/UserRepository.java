package com.memoryjournal.authservice.repository;

import com.memoryjournal.authservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find a user by username.
     *
     * @param username the username to search for
     * @return an Optional containing the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find a user by email.
     *
     * @param email the email to search for
     * @return an Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user exists by username.
     *
     * @param username the username to check
     * @return true if a user with the given username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if a user exists by email.
     *
     * @param email the email to check
     * @return true if a user with the given email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find a user by username or email.
     *
     * @param username the username to search for
     * @param email the email to search for
     * @return an Optional containing the user if found by either username or email
     */
    Optional<User> findByUsernameOrEmail(String username, String email);
}