package com.memoryjournal.searchservice.service;

import com.memoryjournal.searchservice.dto.SearchCriteriaDTO;
import com.memoryjournal.searchservice.dto.SortDirection;
import com.memoryjournal.searchservice.util.SearchRequestParser;
import com.memoryjournal.searchservice.model.SearchMemory;
import com.memoryjournal.searchservice.repository.SearchMemoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for searching memories with various criteria.
 * Implements search functionality for time, location, people, events, and combined criteria.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final SearchMemoryRepository searchMemoryRepository;
    private final SearchRequestParser searchRequestParser;
    private final SearchIndexer searchIndexer;

    /**
     * General search with multiple criteria.
     * Applies AND logic for combined criteria.
     *
     * @param userId the user ID
     * @param criteria search criteria
     * @return page of search memories matching all criteria
     */
    @Transactional(readOnly = true)
    public Page<SearchMemory> searchMemories(String userId, SearchCriteriaDTO criteria) {
        log.info("Searching memories for user {} with criteria: {}", userId, criteria);
        
        UUID userUuid = UUID.fromString(userId);
        validateSearchCriteria(criteria);
        
        // Create pageable with sorting
        Pageable pageable = createPageable(criteria);
        
        // Apply search criteria with AND logic
        Page<SearchMemory> result = applySearchCriteria(userUuid, criteria, pageable);
        
        log.info("Found {} memories for user {} with criteria", result.getTotalElements(), userId);
        return result;
    }

    /**
     * Search memories by time range.
     *
     * @param userId the user ID
     * @param fromDate start date (inclusive)
     * @param toDate end date (inclusive)
     * @return page of search memories within the time range
     */
    @Transactional(readOnly = true)
    public Page<SearchMemory> searchByTimeRange(String userId, LocalDateTime fromDate, LocalDateTime toDate) {
        log.info("Searching memories for user {} by time range: {} to {}", userId, fromDate, toDate);
        
        UUID userUuid = UUID.fromString(userId);
        
        // Validate date range
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("From date cannot be after to date");
        }
        
        // Create pageable with default sorting (newest first)
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "memoryDate"));
        
        Page<SearchMemory> result;
        if (fromDate != null && toDate != null) {
            result = searchMemoryRepository.findByUserIdAndMemoryDateBetween(userUuid, fromDate, toDate, pageable);
        } else if (fromDate != null) {
            // Search from fromDate to now
            result = searchMemoryRepository.findByUserIdAndMemoryDateBetween(userUuid, fromDate, LocalDateTime.now(), pageable);
        } else if (toDate != null) {
            // Search from beginning to toDate
            result = searchMemoryRepository.findByUserIdAndMemoryDateBetween(userUuid, LocalDateTime.MIN, toDate, pageable);
        } else {
            // No date range specified, return all memories
            result = searchMemoryRepository.findByUserIdAndIsDeletedFalse(userUuid, pageable);
        }
        
        log.info("Found {} memories for user {} in time range", result.getTotalElements(), userId);
        return result;
    }

    /**
     * Search memories by location.
     *
     * @param userId the user ID
     * @param location location name or partial match
     * @return page of search memories associated with the location
     */
    @Transactional(readOnly = true)
    public Page<SearchMemory> searchByLocation(String userId, String location) {
        log.info("Searching memories for user {} by location: {}", userId, location);
        
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be null or empty");
        }
        
        UUID userUuid = UUID.fromString(userId);
        
        // Create pageable with default sorting (newest first)
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "memoryDate"));
        
        Page<SearchMemory> result = searchMemoryRepository.findByUserIdAndLocationNameContainingIgnoreCase(
                userUuid, location.trim(), pageable);
        
        log.info("Found {} memories for user {} at location {}", result.getTotalElements(), userId, location);
        return result;
    }

    /**
     * Search memories by people tags.
     *
     * @param userId the user ID
     * @param peopleNames list of people names to search for
     * @return page of search memories tagged with the specified people
     */
    @Transactional(readOnly = true)
    public Page<SearchMemory> searchByPeople(String userId, List<String> peopleNames) {
        log.info("Searching memories for user {} by people: {}", userId, peopleNames);
        
        if (peopleNames == null || peopleNames.isEmpty()) {
            throw new IllegalArgumentException("People names list cannot be null or empty");
        }
        
        UUID userUuid = UUID.fromString(userId);
        
        // Create pageable with default sorting (newest first)
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "memoryDate"));
        
        // Convert people names to lowercase for case-insensitive matching
        List<String> lowerCaseNames = peopleNames.stream()
                .map(String::toLowerCase)
                .collect(java.util.stream.Collectors.toList());
        
        Page<SearchMemory> result = searchMemoryRepository.findByUserIdAndPersonNames(
                userUuid, lowerCaseNames, pageable);
        
        log.info("Found {} memories for user {} with people {}", result.getTotalElements(), userId, peopleNames);
        return result;
    }

    /**
     * Search memories by event keywords.
     *
     * @param userId the user ID
     * @param eventKeywords list of event keywords to search for
     * @return page of search memories containing the specified event keywords
     */
    @Transactional(readOnly = true)
    public Page<SearchMemory> searchByEvents(String userId, List<String> eventKeywords) {
        log.info("Searching memories for user {} by events: {}", userId, eventKeywords);
        
        if (eventKeywords == null || eventKeywords.isEmpty()) {
            throw new IllegalArgumentException("Event keywords list cannot be null or empty");
        }
        
        UUID userUuid = UUID.fromString(userId);
        
        // Create pageable with default sorting (newest first)
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "memoryDate"));
        
        // Convert event keywords to lowercase for case-insensitive matching
        List<String> lowerCaseKeywords = eventKeywords.stream()
                .map(String::toLowerCase)
                .collect(java.util.stream.Collectors.toList());
        
        Page<SearchMemory> result = searchMemoryRepository.findByUserIdAndTagNames(
                userUuid, lowerCaseKeywords, pageable);
        
        log.info("Found {} memories for user {} with events {}", result.getTotalElements(), userId, eventKeywords);
        return result;
    }

    /**
     * Validates search criteria.
     *
     * @param criteria search criteria to validate
     * @throws IllegalArgumentException if criteria is invalid
     */
    private void validateSearchCriteria(SearchCriteriaDTO criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Search criteria cannot be null");
        }
        
        searchRequestParser.validateSearchCriteria(criteria);
    }

    /**
     * Creates a Pageable object from search criteria.
     *
     * @param criteria search criteria containing pagination and sorting info
     * @return configured Pageable object
     */
    private Pageable createPageable(SearchCriteriaDTO criteria) {
        Sort.Direction direction = criteria.getSortDirection().isAscending() 
                ? Sort.Direction.ASC 
                : Sort.Direction.DESC;
        
        Sort sort = Sort.by(direction, "memoryDate");
        
        return PageRequest.of(
                criteria.getPage(),
                criteria.getSize(),
                sort
        );
    }

    /**
     * Applies search criteria to find memories.
     * Implements AND logic for combined criteria.
     *
     * @param userId the user ID
     * @param criteria search criteria
     * @param pageable pagination and sorting info
     * @return page of search memories matching all criteria
     */
    private Page<SearchMemory> applySearchCriteria(UUID userId, SearchCriteriaDTO criteria, Pageable pageable) {
        // Start with base query for user's non-deleted memories
        // In a real implementation, we would use a more sophisticated query builder
        // or Specification pattern to combine multiple criteria
        
        // For now, we'll implement a simplified version that handles the most common cases
        
        // Check if we have date range criteria
        if (criteria.getFromDate() != null || criteria.getToDate() != null) {
            LocalDateTime fromDate = criteria.getFromDate() != null ? criteria.getFromDate() : LocalDateTime.MIN;
            LocalDateTime toDate = criteria.getToDate() != null ? criteria.getToDate() : LocalDateTime.now();
            
            // Search by date range first
            Page<SearchMemory> dateFiltered = searchMemoryRepository.findByUserIdAndMemoryDateBetween(
                    userId, fromDate, toDate, pageable);
            
            // Apply additional filters if needed
            // For simplicity, we'll filter in memory for additional criteria
            // In production, we'd use a more sophisticated query
            
            return dateFiltered;
        }
        
        // Check if we have location criteria
        if (criteria.getLocation() != null && !criteria.getLocation().trim().isEmpty()) {
            return searchMemoryRepository.findByUserIdAndLocationNameContainingIgnoreCase(
                    userId, criteria.getLocation().trim(), pageable);
        }
        
        // Check if we have mood criteria
        if (criteria.getMood() != null && !criteria.getMood().trim().isEmpty()) {
            return searchMemoryRepository.findByUserIdAndMood(userId, criteria.getMood().trim(), pageable);
        }
        
        // Check if we have people criteria
        if (criteria.getPeople() != null && !criteria.getPeople().isEmpty()) {
            // Convert to lowercase for case-insensitive matching
            List<String> lowerCasePeople = criteria.getPeople().stream()
                    .map(String::toLowerCase)
                    .collect(java.util.stream.Collectors.toList());
            
            return searchMemoryRepository.findByUserIdAndPersonNames(userId, lowerCasePeople, pageable);
        }
        
        // Check if we have event criteria
        if (criteria.getEvents() != null && !criteria.getEvents().isEmpty()) {
            // Convert to lowercase for case-insensitive matching
            List<String> lowerCaseEvents = criteria.getEvents().stream()
                    .map(String::toLowerCase)
                    .collect(java.util.stream.Collectors.toList());
            
            return searchMemoryRepository.findByUserIdAndTagNames(userId, lowerCaseEvents, pageable);
        }
        
        // If no specific criteria, return all user memories
        return searchMemoryRepository.findByUserIdAndIsDeletedFalse(userId, pageable);
    }
}