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
@Table(name = "tags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "tag_name", nullable = false, length = 100)
    private String tagName;

    @Column(name = "tag_type", length = 50)
    private String tagType; // "category", "event", "theme", etc.

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ManyToMany relationship with Memory
    @ManyToMany(mappedBy = "tags")
    @Builder.Default
    private List<Memory> memories = new ArrayList<>();

    /**
     * Creates a new tag with the given user ID and tag name.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @param tagType the tag type
     * @return a new Tag instance
     */
    public static Tag create(UUID userId, String tagName, String tagType) {
        return Tag.builder()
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
}