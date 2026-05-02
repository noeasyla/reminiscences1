package com.memoryjournal.searchservice.repository;

import com.memoryjournal.searchservice.model.SearchPerson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for search-optimized person entities.
 */
@Repository
public interface SearchPersonRepository extends JpaRepository<SearchPerson, UUID> {

    /**
     * Find all search people for a specific user.
     *
     * @param userId the user ID
     * @return a list of search people for the user
     */
    List<SearchPerson> findByUserId(UUID userId);

    /**
     * Find a search person by user ID and person name.
     *
     * @param userId the user ID
     * @param personName the person name
     * @return an Optional containing the search person if found
     */
    Optional<SearchPerson> findByUserIdAndPersonName(UUID userId, String personName);

    /**
     * Find search people by user ID and relationship.
     *
     * @param userId the user ID
     * @param relationship the relationship type
     * @return a list of search people with the specified relationship
     */
    List<SearchPerson> findByUserIdAndRelationship(UUID userId, String relationship);

    /**
     * Find search people by user ID and person names.
     *
     * @param userId the user ID
     * @param personNames the list of person names
     * @return a list of search people with the specified names
     */
    List<SearchPerson> findByUserIdAndPersonNameIn(UUID userId, List<String> personNames);

    /**
     * Check if a search person exists for a user by person name.
     *
     * @param userId the user ID
     * @param personName the person name
     * @return true if the search person exists for the user
     */
    boolean existsByUserIdAndPersonName(UUID userId, String personName);

    /**
     * Count search people for a specific user.
     *
     * @param userId the user ID
     * @return the number of search people for the user
     */
    long countByUserId(UUID userId);

    /**
     * Find search people by memory ID.
     *
     * @param memoryId the memory ID
     * @return a list of search people for the memory
     */
    List<SearchPerson> findByMemoryMemoryId(UUID memoryId);

    /**
     * Find search people by memory ID and user ID.
     *
     * @param memoryId the memory ID
     * @param userId the user ID
     * @return a list of search people for the memory and user
     */
    List<SearchPerson> findByMemoryMemoryIdAndUserId(UUID memoryId, UUID userId);

    /**
     * Delete all search people for a memory.
     *
     * @param memoryId the memory ID
     * @return number of records deleted
     */
    long deleteByMemoryMemoryId(UUID memoryId);

    /**
     * Delete all search people for a user.
     *
     * @param userId the user ID
     * @return number of records deleted
     */
    long deleteByUserId(UUID userId);

    /**
     * Find or create a search person for a user.
     * If the person doesn't exist, creates it with the given relationship.
     *
     * @param userId the user ID
     * @param personName the person name
     * @param relationship the relationship type
     * @return the existing or newly created search person
     */
    default SearchPerson findOrCreate(UUID userId, String personName, String relationship) {
        return findByUserIdAndPersonName(userId, personName)
                .orElseGet(() -> {
                    SearchPerson newPerson = SearchPerson.create(userId, personName, relationship);
                    return save(newPerson);
                });
    }
}