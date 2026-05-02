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
 * Search-optimized tag entity for full-text search.
 */
@Entity
@Table(name = "search_tags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchTag {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "memory_id", nullable = false)
    private SearchMemory memory;

    @Column(name = "user_id", nullable = false)
    @GenericField
    private UUID userId;

    @Column(name = "tag_name", nullable = false, length = 100)
    @FullTextField
    private String tagName;

    @Column(name = "tag_type", length = 50)
    @FullTextField
    private String tagType; // "category", "event", "theme", etc.

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Creates a new search tag.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @param tagType the tag type
     * @return a new SearchTag instance
     */
    public static SearchTag create(UUID userId, String tagName, String tagType) {
        return SearchTag.builder()
                .userId(userId)
                .tagName(tagName)
                .tagType(tagType)
                .build();
    }

    /**
     * Checks if this tag belongs to the specified user.
     *
     * @param userId the user ID to check
     * @return true if this tag belongs to the user, false otherwise
     */
    public boolean belongsToUser(UUID userId) {
        return this.userId.equals(userId);
    }

    /**
     * Checks if this tag matches the given tag name.
     *
     * @param tagName the tag name to check (case-insensitive)
     * @return true if the tag name matches, false otherwise
     */
    public boolean hasTagName(String tagName) {
        if (this.tagName == null || tagName == null) {
            return false;
        }
        return this.tagName.equalsIgnoreCase(tagName);
    }

    /**
     * Checks if this tag is of the given type.
     *
     * @param tagType the tag type to check (case-insensitive)
     * @return true if the tag type matches, false otherwise
     */
    public boolean isOfType(String tagType) {
        if (this.tagType == null || tagType == null) {
            return false;
        }
        return this.tagType.equalsIgnoreCase(tagType);
    }
}