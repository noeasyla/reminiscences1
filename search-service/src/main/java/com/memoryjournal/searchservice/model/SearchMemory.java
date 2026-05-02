package com.memoryjournal.searchservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.FullTextField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.GenericField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.Indexed;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.IndexedEmbedded;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Search-optimized memory entity for full-text search.
 * This entity is indexed by Hibernate Search/Lucene for fast search operations.
 */
@Entity
@Table(name = "search_memories")
@Indexed
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchMemory {

    @Id
    @Column(name = "memory_id")
    private UUID memoryId;

    @Column(name = "user_id", nullable = false)
    @GenericField
    private UUID userId;

    @Column(columnDefinition = "TEXT")
    @FullTextField(analyzer = "english")
    private String description;

    @Column(length = 50)
    @FullTextField
    private String mood; // HAPPY, SAD, NEUTRAL, EXCITED, etc.

    @Column(columnDefinition = "TEXT")
    @FullTextField(analyzer = "english")
    private String feelings; // Free-text feelings description

    @Column(precision = 10, scale = 8)
    @GenericField
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    @GenericField
    private BigDecimal longitude;

    @Column(name = "location_name", length = 255)
    @FullTextField
    private String locationName;

    @Column(name = "memory_date", nullable = false)
    @GenericField
    private LocalDateTime memoryDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    @GenericField
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    // Search tags for events, categories, etc.
    @OneToMany(mappedBy = "memory", cascade = CascadeType.ALL, orphanRemoval = true)
    @IndexedEmbedded
    @Builder.Default
    private List<SearchTag> tags = new ArrayList<>();

    // Search people mentioned in memories
    @OneToMany(mappedBy = "memory", cascade = CascadeType.ALL, orphanRemoval = true)
    @IndexedEmbedded
    @Builder.Default
    private List<SearchPerson> people = new ArrayList<>();

    /**
     * Adds a tag to this memory.
     *
     * @param tag the tag to add
     */
    public void addTag(SearchTag tag) {
        tags.add(tag);
        tag.setMemory(this);
    }

    /**
     * Removes a tag from this memory.
     *
     * @param tag the tag to remove
     */
    public void removeTag(SearchTag tag) {
        tags.remove(tag);
        tag.setMemory(null);
    }

    /**
     * Adds a person to this memory.
     *
     * @param person the person to add
     */
    public void addPerson(SearchPerson person) {
        people.add(person);
        person.setMemory(this);
    }

    /**
     * Removes a person from this memory.
     *
     * @param person the person to remove
     */
    public void removePerson(SearchPerson person) {
        people.remove(person);
        person.setMemory(null);
    }

    /**
     * Checks if this memory belongs to the specified user.
     *
     * @param userId the user ID to check
     * @return true if this memory belongs to the user, false otherwise
     */
    public boolean belongsToUser(UUID userId) {
        return this.userId.equals(userId);
    }

    /**
     * Checks if this memory matches the given mood.
     *
     * @param mood the mood to check
     * @return true if the mood matches (case-insensitive), false otherwise
     */
    public boolean hasMood(String mood) {
        if (this.mood == null || mood == null) {
            return false;
        }
        return this.mood.equalsIgnoreCase(mood);
    }

    /**
     * Checks if this memory is within the given time range.
     *
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return true if memory date is within range, false otherwise
     */
    public boolean isWithinTimeRange(LocalDateTime startDate, LocalDateTime endDate) {
        return (memoryDate.isAfter(startDate) || memoryDate.equals(startDate)) &&
               (memoryDate.isBefore(endDate) || memoryDate.equals(endDate));
    }

    /**
     * Checks if this memory has the given location.
     *
     * @param location the location to check (case-insensitive partial match)
     * @return true if location matches, false otherwise
     */
    public boolean hasLocation(String location) {
        if (this.locationName == null || location == null) {
            return false;
        }
        return this.locationName.toLowerCase().contains(location.toLowerCase());
    }
}