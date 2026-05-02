package com.memoryjournal.memoryservice.repository;

import com.memoryjournal.memoryservice.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PersonRepository extends JpaRepository<Person, UUID> {

    /**
     * Find all people for a specific user.
     *
     * @param userId the user ID
     * @return a list of people for the user
     */
    List<Person> findByUserId(UUID userId);

    /**
     * Find a person by user ID and person name.
     *
     * @param userId the user ID
     * @param personName the person name
     * @return an Optional containing the person if found
     */
    Optional<Person> findByUserIdAndPersonName(UUID userId, String personName);

    /**
     * Find people by user ID and relationship.
     *
     * @param userId the user ID
     * @param relationship the relationship type
     * @return a list of people with the specified relationship
     */
    List<Person> findByUserIdAndRelationship(UUID userId, String relationship);

    /**
     * Find people by user ID and person names.
     *
     * @param userId the user ID
     * @param personNames the list of person names
     * @return a list of people with the specified names
     */
    List<Person> findByUserIdAndPersonNameIn(UUID userId, List<String> personNames);

    /**
     * Check if a person exists for a user by person name.
     *
     * @param userId the user ID
     * @param personName the person name
     * @return true if the person exists for the user
     */
    boolean existsByUserIdAndPersonName(UUID userId, String personName);

    /**
     * Count people for a specific user.
     *
     * @param userId the user ID
     * @return the number of people for the user
     */
    long countByUserId(UUID userId);

    /**
     * Find people by user ID with pagination.
     *
     * @param userId the user ID
     * @return a list of people for the user
     */
    @Query("SELECT p FROM Person p WHERE p.userId = :userId ORDER BY p.createdAt DESC")
    List<Person> findPeopleByUserIdWithPagination(@Param("userId") UUID userId);

    /**
     * Find or create a person for a user.
     * If the person doesn't exist, creates it with the given relationship.
     *
     * @param userId the user ID
     * @param personName the person name
     * @param relationship the relationship type
     * @return the existing or newly created person
     */
    default Person findOrCreate(UUID userId, String personName, String relationship) {
        return findByUserIdAndPersonName(userId, personName)
                .orElseGet(() -> {
                    Person newPerson = Person.create(userId, personName, relationship);
                    return save(newPerson);
                });
    }
}