package com.memoryjournal.memoryservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "people")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "person_name", nullable = false, length = 100)
    private String personName;

    @Column(length = 50)
    private String relationship; // "friend", "family", "colleague", etc.

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ManyToMany relationship with Memory
    @ManyToMany(mappedBy = "people")
    @Builder.Default
    private List<Memory> memories = new ArrayList<>();

    /**
     * Creates a new person with the given user ID and person name.
     *
     * @param userId the user ID
     * @param personName the person name
     * @param relationship the relationship type
     * @return a new Person instance
     */
    public static Person create(UUID userId, String personName, String relationship) {
        return Person.builder()
                .userId(userId)
                .personName(personName)
                .relationship(relationship)
                .build();
    }

    /**
     * Checks if this person belongs to the specified user.
     *
     * @param userId the user ID to check
     * @return true if this person belongs to the user, false otherwise
     */
    public boolean belongsToUser(UUID userId) {
        return this.userId.equals(userId);
    }
}