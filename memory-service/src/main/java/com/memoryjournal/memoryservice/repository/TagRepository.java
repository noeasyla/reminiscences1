package com.memoryjournal.memoryservice.repository;

import com.memoryjournal.memoryservice.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {

    /**
     * Find all tags for a specific user.
     *
     * @param userId the user ID
     * @return a list of tags for the user
     */
    List<Tag> findByUserId(UUID userId);

    /**
     * Find a tag by user ID and tag name.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @return an Optional containing the tag if found
     */
    Optional<Tag> findByUserIdAndTagName(UUID userId, String tagName);

    /**
     * Find tags by user ID and tag type.
     *
     * @param userId the user ID
     * @param tagType the tag type
     * @return a list of tags with the specified type
     */
    List<Tag> findByUserIdAndTagType(UUID userId, String tagType);

    /**
     * Find tags by user ID and tag names.
     *
     * @param userId the user ID
     * @param tagNames the list of tag names
     * @return a list of tags with the specified names
     */
    List<Tag> findByUserIdAndTagNameIn(UUID userId, List<String> tagNames);

    /**
     * Check if a tag exists for a user by tag name.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @return true if the tag exists for the user
     */
    boolean existsByUserIdAndTagName(UUID userId, String tagName);

    /**
     * Count tags for a specific user.
     *
     * @param userId the user ID
     * @return the number of tags for the user
     */
    long countByUserId(UUID userId);

    /**
     * Find tags by user ID with pagination.
     *
     * @param userId the user ID
     * @return a list of tags for the user
     */
    @Query("SELECT t FROM Tag t WHERE t.userId = :userId ORDER BY t.createdAt DESC")
    List<Tag> findTagsByUserIdWithPagination(@Param("userId") UUID userId);

    /**
     * Find or create a tag for a user.
     * If the tag doesn't exist, creates it with the given type.
     *
     * @param userId the user ID
     * @param tagName the tag name
     * @param tagType the tag type
     * @return the existing or newly created tag
     */
    default Tag findOrCreate(UUID userId, String tagName, String tagType) {
        return findByUserIdAndTagName(userId, tagName)
                .orElseGet(() -> {
                    Tag newTag = Tag.create(userId, tagName, tagType);
                    return save(newTag);
                });
    }
}