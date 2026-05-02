package com.memoryjournal.memoryservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "memories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Memory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 50)
    private String mood; // HAPPY, SAD, NEUTRAL, EXCITED, etc.

    @Column(columnDefinition = "TEXT")
    private String feelings; // Free-text feelings description

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "location_name", length = 255)
    private String locationName;

    @Column(name = "memory_date", nullable = false)
    private LocalDateTime memoryDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    // OneToMany relationship with MediaFile
    @OneToMany(mappedBy = "memory", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MediaFile> mediaFiles = new ArrayList<>();

    // ManyToMany relationship with Tag
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "memory_tags",
        joinColumns = @JoinColumn(name = "memory_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private List<Tag> tags = new ArrayList<>();

    // ManyToMany relationship with Person
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "memory_people",
        joinColumns = @JoinColumn(name = "memory_id"),
        inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    @Builder.Default
    private List<Person> people = new ArrayList<>();

    /**
     * Adds a media file to this memory.
     *
     * @param mediaFile the media file to add
     */
    public void addMediaFile(MediaFile mediaFile) {
        mediaFiles.add(mediaFile);
        mediaFile.setMemory(this);
    }

    /**
     * Removes a media file from this memory.
     *
     * @param mediaFile the media file to remove
     */
    public void removeMediaFile(MediaFile mediaFile) {
        mediaFiles.remove(mediaFile);
        mediaFile.setMemory(null);
    }

    /**
     * Adds a tag to this memory.
     *
     * @param tag the tag to add
     */
    public void addTag(Tag tag) {
        tags.add(tag);
        tag.getMemories().add(this);
    }

    /**
     * Removes a tag from this memory.
     *
     * @param tag the tag to remove
     */
    public void removeTag(Tag tag) {
        tags.remove(tag);
        tag.getMemories().remove(this);
    }

    /**
     * Adds a person to this memory.
     *
     * @param person the person to add
     */
    public void addPerson(Person person) {
        people.add(person);
        person.getMemories().add(this);
    }

    /**
     * Removes a person from this memory.
     *
     * @param person the person to remove
     */
    public void removePerson(Person person) {
        people.remove(person);
        person.getMemories().remove(this);
    }

    /**
     * Soft delete this memory.
     */
    public void softDelete() {
        this.isDeleted = true;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Restore this memory from soft delete.
     */
    public void restore() {
        this.isDeleted = false;
        this.updatedAt = LocalDateTime.now();
    }
}