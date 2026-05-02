package com.memoryjournal.memoryservice.service;

import com.memoryjournal.memoryservice.dto.MemoryCreateDTO;
import com.memoryjournal.memoryservice.dto.MemoryResponseDTO;
import com.memoryjournal.memoryservice.dto.MemoryUpdateDTO;
import com.memoryjournal.memoryservice.dto.MoodDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.UUID;

public interface MemoryService {
    
    /**
     * Create a new memory for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param memoryCreateDTO the memory data to create
     * @return the created memory response DTO
     */
    MemoryResponseDTO createMemory(UUID userId, MemoryCreateDTO memoryCreateDTO);
    
    /**
     * Get a memory by ID with authorization check.
     * 
     * @param userId the ID of the authenticated user
     * @param memoryId the ID of the memory to retrieve
     * @return the memory response DTO
     */
    MemoryResponseDTO getMemory(UUID userId, UUID memoryId);
    
    /**
     * Get paginated list of memories for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param pageable pagination information
     * @return a page of memory response DTOs
     */
    Page<MemoryResponseDTO> getUserMemories(UUID userId, Pageable pageable);
    
    /**
     * Update an existing memory with authorization check.
     * 
     * @param userId the ID of the authenticated user
     * @param memoryId the ID of the memory to update
     * @param memoryUpdateDTO the updated memory data
     * @return the updated memory response DTO
     */
    MemoryResponseDTO updateMemory(UUID userId, UUID memoryId, MemoryUpdateDTO memoryUpdateDTO);
    
    /**
     * Soft delete a memory (mark as deleted) with authorization check.
     * 
     * @param userId the ID of the authenticated user
     * @param memoryId the ID of the memory to delete
     */
    void deleteMemory(UUID userId, UUID memoryId);
    
    /**
     * Record or update mood for a memory with authorization check.
     * 
     * @param userId the ID of the authenticated user
     * @param memoryId the ID of the memory
     * @param moodDTO the mood data to record
     * @return the updated memory response DTO
     */
    MemoryResponseDTO recordMood(UUID userId, UUID memoryId, MoodDTO moodDTO);
    
    /**
     * Search memories by date range for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @param pageable pagination information
     * @return a page of memory response DTOs within the date range
     */
    Page<MemoryResponseDTO> searchByDateRange(UUID userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Search memories by mood for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param mood the mood value to search for
     * @param pageable pagination information
     * @return a page of memory response DTOs with the specified mood
     */
    Page<MemoryResponseDTO> searchByMood(UUID userId, String mood, Pageable pageable);
    
    /**
     * Search memories by location for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param locationName the location name to search for
     * @param pageable pagination information
     * @return a page of memory response DTOs with the specified location
     */
    Page<MemoryResponseDTO> searchByLocation(UUID userId, String locationName, Pageable pageable);
    
    /**
     * Search memories by description text for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param searchText the text to search for in descriptions
     * @param pageable pagination information
     * @return a page of memory response DTOs containing the search text
     */
    Page<MemoryResponseDTO> searchByDescription(UUID userId, String searchText, Pageable pageable);
    
    /**
     * Search memories by tag for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param tagId the ID of the tag to search for
     * @param pageable pagination information
     * @return a page of memory response DTOs tagged with the specified tag
     */
    Page<MemoryResponseDTO> searchByTag(UUID userId, UUID tagId, Pageable pageable);
    
    /**
     * Search memories by person for the authenticated user.
     * 
     * @param userId the ID of the authenticated user
     * @param personId the ID of the person to search for
     * @param pageable pagination information
     * @return a page of memory response DTOs that include the specified person
     */
    Page<MemoryResponseDTO> searchByPerson(UUID userId, UUID personId, Pageable pageable);
}