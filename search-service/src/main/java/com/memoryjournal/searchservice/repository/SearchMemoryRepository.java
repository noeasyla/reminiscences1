package com.memoryjournal.searchservice.repository;

import com.memoryjournal.searchservice.model.SearchMemory;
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

/**
 * Repository for search-optimized memory entities.
 */
@Repository
public interface SearchMemoryRepository extends JpaRepository<SearchMemory, UUID> {

    /**
     * Find all search memories for a specific user.
     *
     * @param userId the user ID
     * @param pageable pagination information
     * @return a page of search memories for the user
     */
    Page<SearchMemory> findByUserId(UUID userId, Pageable pageable);

    /**
     * Find all non-deleted search memories for a specific user.
     *
     * @param userId the user ID
     * @param pageable pagination information
     * @return a page of non-deleted search memories for the user
     */
    Page<SearchMemory> findByUserIdAndIsDeletedFalse(UUID userId, Pageable pageable);

    /**
     * Find a search memory by memory ID and user ID.
     *
     * @param memoryId the memory ID
     * @param userId the user ID
     * @return an Optional containing the search memory if found
     */
    Optional<SearchMemory> findByMemoryIdAndUserId(UUID memoryId, UUID userId);

    /**
     * Find search memories by user ID and date range.
     *
     * @param userId the user ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return a page of search memories within the date range
     */
    Page<SearchMemory> findByUserIdAndMemoryDateBetween(
            UUID userId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);

    /**
     * Find search memories by user ID and mood.
     *
     * @param userId the user ID
     * @param mood the mood value
     * @param pageable pagination information
     * @return a page of search memories with the specified mood
     */
    Page<SearchMemory> findByUserIdAndMood(UUID userId, String mood, Pageable pageable);

    /**
     * Find search memories by user ID and location name.
     *
     * @param userId the user ID
     * @param locationName the location name (case-insensitive)
     * @param pageable pagination information
     * @return a page of search memories with the specified location
     */
    Page<SearchMemory> findByUserIdAndLocationNameContainingIgnoreCase(
            UUID userId,
            String locationName,
            Pageable pageable);

    /**
     * Search search memories by user ID and description text.
     *
     * @param userId the user ID
     * @param searchText the text to search for in descriptions
     * @param pageable pagination information
     * @return a page of search memories containing the search text
     */
    @Query("SELECT sm FROM SearchMemory sm WHERE sm.userId = :userId AND sm.isDeleted = false " +
           "AND LOWER(sm.description) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    Page<SearchMemory> searchByDescription(
            @Param("userId") UUID userId,
            @Param("searchText") String searchText,
            Pageable pageable);

    /**
     * Find search memories by user ID and tag name.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @param pageable pagination information
     * @return a page of search memories with the specified tag
     */
    @Query("SELECT sm FROM SearchMemory sm JOIN sm.tags t WHERE sm.userId = :userId AND sm.isDeleted = false " +
           "AND LOWER(t.tagName) LIKE LOWER(CONCAT('%', :tagName, '%'))")
    Page<SearchMemory> findByUserIdAndTagName(
            @Param("userId") UUID userId,
            @Param("tagName") String tagName,
            Pageable pageable);

    /**
     * Find search memories by user ID and person name.
     *
     * @param userId the user ID
     * @param personName the person name
     * @param pageable pagination information
     * @return a page of search memories with the specified person
     */
    @Query("SELECT sm FROM SearchMemory sm JOIN sm.people p WHERE sm.userId = :userId AND sm.isDeleted = false " +
           "AND LOWER(p.personName) LIKE LOWER(CONCAT('%', :personName, '%'))")
    Page<SearchMemory> findByUserIdAndPersonName(
            @Param("userId") UUID userId,
            @Param("personName") String personName,
            Pageable pageable);

    /**
     * Find search memories by user ID and multiple tag names.
     *
     * @param userId the user ID
     * @param tagNames list of tag names
     * @param pageable pagination information
     * @return a page of search memories with any of the specified tags
     */
    @Query("SELECT DISTINCT sm FROM SearchMemory sm JOIN sm.tags t WHERE sm.userId = :userId AND sm.isDeleted = false " +
           "AND LOWER(t.tagName) IN :tagNames")
    Page<SearchMemory> findByUserIdAndTagNames(
            @Param("userId") UUID userId,
            @Param("tagNames") List<String> tagNames,
            Pageable pageable);

    /**
     * Find search memories by user ID and multiple person names.
     *
     * @param userId the user ID
     * @param personNames list of person names
     * @param pageable pagination information
     * @return a page of search memories with any of the specified people
     */
    @Query("SELECT DISTINCT sm FROM SearchMemory sm JOIN sm.people p WHERE sm.userId = :userId AND sm.isDeleted = false " +
           "AND LOWER(p.personName) IN :personNames")
    Page<SearchMemory> findByUserIdAndPersonNames(
            @Param("userId") UUID userId,
            @Param("personNames") List<String> personNames,
            Pageable pageable);

    /**
     * Count search memories for a specific user.
     *
     * @param userId the user ID
     * @return the number of search memories for the user
     */
    long countByUserId(UUID userId);

    /**
     * Count non-deleted search memories for a specific user.
     *
     * @param userId the user ID
     * @return the number of non-deleted search memories for the user
     */
    long countByUserIdAndIsDeletedFalse(UUID userId);

    /**
     * Find all search memory IDs for a user.
     *
     * @param userId the user ID
     * @return list of memory IDs
     */
    @Query("SELECT sm.memoryId FROM SearchMemory sm WHERE sm.userId = :userId")
    List<UUID> findMemoryIdsByUserId(@Param("userId") UUID userId);

    /**
     * Delete all search memories for a user.
     *
     * @param userId the user ID
     * @return number of records deleted
     */
    long deleteByUserId(UUID userId);
}