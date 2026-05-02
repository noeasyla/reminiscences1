package com.memoryjournal.searchservice.repository;

import com.memoryjournal.searchservice.model.SearchTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for search-optimized tag entities.
 */
@Repository
public interface SearchTagRepository extends JpaRepository<SearchTag, UUID> {

    /**
     * Find all search tags for a specific user.
     *
     * @param userId the user ID
     * @return a list of search tags for the user
     */
    List<SearchTag> findByUserId(UUID userId);

    /**
     * Find a search tag by user ID and tag name.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @return an Optional containing the search tag if found
     */
    Optional<SearchTag> findByUserIdAndTagName(UUID userId, String tagName);

    /**
     * Find search tags by user ID and tag type.
     *
     * @param userId the user ID
     * @param tagType the tag type
     * @return a list of search tags with the specified type
     */
    List<SearchTag> findByUserIdAndTagType(UUID userId, String tagType);

    /**
     * Find search tags by user ID and tag names.
     *
     * @param userId the user ID
     * @param tagNames the list of tag names
     * @return a list of search tags with the specified names
     */
    List<SearchTag> findByUserIdAndTagNameIn(UUID userId, List<String> tagNames);

    /**
     * Check if a search tag exists for a user by tag name.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @return true if the search tag exists for the user
     */
    boolean existsByUserIdAndTagName(UUID userId, String tagName);

    /**
     * Count search tags for a specific user.
     *
     * @param userId the user ID
     * @return the number of search tags for the user
     */
    long countByUserId(UUID userId);

    /**
     * Find search tags by memory ID.
     *
     * @param memoryId the memory ID
     * @return a list of search tags for the memory
     */
    List<SearchTag> findByMemoryMemoryId(UUID memoryId);

    /**
     * Find search tags by memory ID and user ID.
     *
     * @param memoryId the memory ID
     * @param userId the user ID
     * @return a list of search tags for the memory and user
     */
    List<SearchTag> findByMemoryMemoryIdAndUserId(UUID memoryId, UUID userId);

    /**
     * Delete all search tags for a memory.
     *
     * @param memoryId the memory ID
     * @return number of records deleted
     */
    long deleteByMemoryMemoryId(UUID memoryId);

    /**
     * Delete all search tags for a user.
     *
     * @param userId the user ID
     * @return number of records deleted
     */
    long deleteByUserId(UUID userId);

    /**
     * Find or create a search tag for a user.
     * If the tag doesn't exist, creates it with the given type.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @param tagType the tag type
     * @return the existing or newly created search tag
     */
    default SearchTag findOrCreate(UUID userId, String tagName, String tagType) {
        return findByUserIdAndTagName(userId, tagName)
                .orElseGet(() -> {
                    SearchTag newTag = SearchTag.create(userId, tagName, tagType);
                    return save(newTag);
                });
    }
}