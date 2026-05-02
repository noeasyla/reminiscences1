package com.memoryjournal.mediaservice.repository;

import com.memoryjournal.mediaservice.model.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MediaRepository extends JpaRepository<MediaFile, UUID> {

    /**
     * Find all media files for a specific user.
     *
     * @param userId the user ID
     * @return list of media files belonging to the user
     */
    List<MediaFile> findByUserId(UUID userId);

    /**
     * Find all media files for a specific memory.
     *
     * @param memoryId the memory ID
     * @return list of media files attached to the memory
     */
    List<MediaFile> findByMemoryId(UUID memoryId);

    /**
     * Find all media files for a specific user and memory.
     *
     * @param userId the user ID
     * @param memoryId the memory ID
     * @return list of media files belonging to the user and attached to the memory
     */
    List<MediaFile> findByUserIdAndMemoryId(UUID userId, UUID memoryId);

    /**
     * Find a media file by its storage key.
     *
     * @param storageKey the storage key
     * @return an Optional containing the media file if found
     */
    Optional<MediaFile> findByStorageKey(String storageKey);

    /**
     * Find a media file by user ID and storage key.
     *
     * @param userId the user ID
     * @param storageKey the storage key
     * @return an Optional containing the media file if found
     */
    Optional<MediaFile> findByUserIdAndStorageKey(UUID userId, String storageKey);

    /**
     * Count media files for a specific user.
     *
     * @param userId the user ID
     * @return count of media files belonging to the user
     */
    long countByUserId(UUID userId);

    /**
     * Count media files for a specific memory.
     *
     * @param memoryId the memory ID
     * @return count of media files attached to the memory
     */
    long countByMemoryId(UUID memoryId);

    /**
     * Find all non-deleted media files for a user.
     *
     * @param userId the user ID
     * @return list of non-deleted media files belonging to the user
     */
    List<MediaFile> findByUserIdAndIsDeletedFalse(UUID userId);

    /**
     * Find all non-deleted media files for a memory.
     *
     * @param memoryId the memory ID
     * @return list of non-deleted media files attached to the memory
     */
    List<MediaFile> findByMemoryIdAndIsDeletedFalse(UUID memoryId);

    /**
     * Soft delete all media files for a memory by marking them as deleted.
     *
     * @param memoryId the memory ID
     * @return number of media files marked as deleted
     */
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE MediaFile m SET m.isDeleted = true WHERE m.memoryId = :memoryId")
    int softDeleteByMemoryId(UUID memoryId);

    /**
     * Soft delete a media file by ID.
     *
     * @param id the media file ID
     * @return 1 if the media file was marked as deleted, 0 otherwise
     */
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE MediaFile m SET m.isDeleted = true WHERE m.id = :id")
    int softDeleteById(UUID id);
}