package com.memoryjournal.memoryservice.repository;

import com.memoryjournal.memoryservice.model.Memory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MemoryRepository extends JpaRepository<Memory, UUID> {

    /**
     * Find all memories for a specific user.
     *
     * @param userId the user ID
     * @param pageable pagination information
     * @return a page of memories for the user
     */
    Page<Memory> findByUserId(UUID userId, Pageable pageable);

    /**
     * Find all non-deleted memories for a specific user.
     *
     * @param userId the user ID
     * @param pageable pagination information
     * @return a page of non-deleted memories for the user
     */
    Page<Memory> findByUserIdAndIsDeletedFalse(UUID userId, Pageable pageable);

    /**
     * Find a memory by ID and user ID.
     *
     * @param id the memory ID
     * @param userId the user ID
     * @return an Optional containing the memory if found
     */
    Optional<Memory> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Find a non-deleted memory by ID and user ID.
     *
     * @param id the memory ID
     * @param userId the user ID
     * @return an Optional containing the memory if found and not deleted
     */
    Optional<Memory> findByIdAndUserIdAndIsDeletedFalse(UUID id, UUID userId);

    /**
     * Find memories by user ID and date range.
     *
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return a page of memories within the date range
     */
    Page<Memory> findByUserIdAndMemoryDateBetween(
            UUID userId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);

    /**
     * Find memories by user ID and mood.
     *
     * @param userId the user ID
     * @param mood the mood value
     * @param pageable pagination information
     * @return a page of memories with the specified mood
     */
    Page<Memory> findByUserIdAndMood(UUID userId, String mood, Pageable pageable);

    /**
     * Find memories by user ID and location name.
     *
     * @param userId the user ID
     * @param locationName the location name (case-insensitive)
     * @param pageable pagination information
     * @return a page of memories with the specified location
     */
    Page<Memory> findByUserIdAndLocationNameContainingIgnoreCase(
            UUID userId,
            String locationName,
            Pageable pageable);

    /**
     * Search memories by user ID and description text.
     *
     * @param userId the user ID
     * @param searchText the text to search for in descriptions
     * @param pageable pagination information
     * @return a page of memories containing the search text
     */
    @Query("SELECT m FROM Memory m WHERE m.userId = :userId AND m.isDeleted = false " +
           "AND LOWER(m.description) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    Page<Memory> searchByDescription(
            @Param("userId") UUID userId,
            @Param("searchText") String searchText,
            Pageable pageable);

    /**
     * Count memories for a specific user.
     *
     * @param userId the user ID
     * @return the number of memories for the user
     */
    long countByUserId(UUID userId);

    /**
     * Count non-deleted memories for a specific user.
     *
     * @param userId the user ID
     * @return the number of non-deleted memories for the user
     */
    long countByUserIdAndIsDeletedFalse(UUID userId);

    /**
     * Find all memories tagged with a specific tag ID.
     *
     * @param userId the user ID
     * @param tagId the tag ID
     * @param pageable pagination information
     * @return a page of memories tagged with the specified tag
     */
    @Query("SELECT m FROM Memory m JOIN m.tags t WHERE m.userId = :userId AND t.id = :tagId AND m.isDeleted = false")
    Page<Memory> findByUserIdAndTagId(
            @Param("userId") UUID userId,
            @Param("tagId") UUID tagId,
            Pageable pageable);

    /**
     * Find all memories that include a specific person.
     *
     * @param userId the user ID
     * @param personId the person ID
     * @param pageable pagination information
     * @return a page of memories that include the specified person
     */
    @Query("SELECT m FROM Memory m JOIN m.people p WHERE m.userId = :userId AND p.id = :personId AND m.isDeleted = false")
    Page<Memory> findByUserIdAndPersonId(
            @Param("userId") UUID userId,
            @Param("personId") UUID personId,
            Pageable pageable);
}