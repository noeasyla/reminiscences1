package com.memoryjournal.searchservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.FullTextField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.GenericField;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Search-optimized person entity for full-text search.
 */
@Entity
@Table(name = "search_people")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchPerson {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "memory_id", nullable = false)
    private SearchMemory memory;

    @Column(name = "user_id", nullable = false)
    @GenericField
    private UUID userId;

    @Column(name = "person_name", nullable = false, length = 100)
    @FullTextField
    private String personName;

    @Column(length = 50)
    @FullTextField
    private String relationship; // "friend", "family", "colleague", etc.

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Creates a new search person.
     *
     * @param userId the user ID
     * @param personName the person name
     * @param relationship the relationship type
     * @return a new SearchPerson instance
     */
    public static SearchPerson create(UUID userId, String personName, String relationship) {
        return SearchPerson.builder()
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

    /**
     * Checks if this person matches the given person name.
     *
     * @param personName the person name to check (case-insensitive)
     * @return true if the person name matches, false otherwise
     */
    public boolean hasPersonName(String personName) {
        if (this.personName == null || personName == null) {
            return false;
        }
        return this.personName.equalsIgnoreCase(personName);
    }

    /**
     * Checks if this person has the given relationship.
     *
     * @param relationship the relationship to check (case-insensitive)
     * @return true if the relationship matches, false otherwise
     */
    public boolean hasRelationship(String relationship) {
        if (this.relationship == null || relationship == null) {
            return false;
        }
        return this.relationship.equalsIgnoreCase(relationship);
    }
}