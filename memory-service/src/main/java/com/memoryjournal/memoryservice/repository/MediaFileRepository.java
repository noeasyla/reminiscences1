package com.memoryjournal.memoryservice.repository;

import com.memoryjournal.memoryservice.model.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MediaFileRepository extends JpaRepository<MediaFile, UUID> {

    /**
     * Find all media files for a specific user.
     *
     * @param userId the user ID
     * @return a list of media files for the user
     */
    List<MediaFile> findByUserId(UUID userId);

    /**
     * Find all media files for a specific memory.
     *
     * @param memoryId the memory ID
     * @return a list of media files for the memory
     */
    List<MediaFile> findByMemoryId(UUID memoryId);

    /**
     * Find all media files for a specific user and memory.
     *
     * @param userId the user ID
     * @param memoryId the memory ID
     * @return a list of media files for the user and memory
     */
    List<MediaFile> findByUserIdAndMemoryId(UUID userId, UUID memoryId);

    /**
     * Find a media file by ID and user ID.
     *
     * @param id the media file ID
     * @param userId the user ID
     * @return an Optional containing the media file if found
     */
    Optional<MediaFile> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Find non-deleted media files for a specific memory.
     *
     * @param memoryId the memory ID
     * @return a list of non-deleted media files for the memory
     */
    List<MediaFile> findByMemoryIdAndIsDeletedFalse(UUID memoryId);

    /**
     * Find media files by user ID and file type.
     *
     * @param userId the user ID
     * @param fileType the file type ("IMAGE" or "VIDEO")
     * @return a list of media files with the specified type
     */
    List<MediaFile> findByUserIdAndFileType(UUID userId, String fileType);

    /**
     * Find media files by storage provider.
     *
     * @param storageProvider the storage provider ("LOCAL", "S3", etc.)
     * @return a list of media files using the specified storage provider
     */
    List<MediaFile> findByStorageProvider(String storageProvider);

    /**
     * Count media files for a specific user.
     *
     * @param userId the user ID
     * @return the number of media files for the user
     */
    long countByUserId(UUID userId);

    /**
     * Count non-deleted media files for a specific user.
     *
     * @param userId the user ID
     * @return the number of non-deleted media files for the user
     */
    long countByUserIdAndIsDeletedFalse(UUID userId);

    /**
     * Count media files for a specific memory.
     *
     * @param memoryId the memory ID
     * @return the number of media files for the memory
     */
    long countByMemoryId(UUID memoryId);

    /**
     * Count non-deleted media files for a specific memory.
     *
     * @param memoryId the memory ID
     * @return the number of non-deleted media files for the memory
     */
    long countByMemoryIdAndIsDeletedFalse(UUID memoryId);

    /**
     * Find media files by storage key.
     *
     * @param storageKey the storage key
     * @return an Optional containing the media file if found
     */
    Optional<MediaFile> findByStorageKey(String storageKey);

    /**
     * Soft delete all media files for a specific memory.
     *
     * @param memoryId the memory ID
     */
    @Query("UPDATE MediaFile m SET m.isDeleted = true WHERE m.memory.id = :memoryId")
    void softDeleteByMemoryId(@Param("memoryId") UUID memoryId);

    /**
     * Restore all soft-deleted media files for a specific memory.
     *
     * @param memoryId the memory ID
     */
    @Query("UPDATE MediaFile m SET m.isDeleted = false WHERE m.memory.id = :memoryId")
    void restoreByMemoryId(@Param("memoryId") UUID memoryId);
}