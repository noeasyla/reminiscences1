package com.memoryjournal.searchservice.util;

import com.memoryjournal.searchservice.dto.SearchCriteriaDTO;
import com.memoryjournal.searchservice.dto.SortDirection;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Parser for search request parameters.
 * Validates and parses search criteria from request parameters.
 */
@Component
@Slf4j
public class SearchRequestParser {
    
    private static final DateTimeFormatter DATE_TIME_FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    /**
     * Parses search criteria from individual request parameters.
     * 
     * @param fromDateStr start date string (format: yyyy-MM-dd'T'HH:mm:ss)
     * @param toDateStr end date string (format: yyyy-MM-dd'T'HH:mm:ss)
     * @param location location name
     * @param peopleStr comma-separated list of people names
     * @param eventsStr comma-separated list of event keywords
     * @param mood mood value
     * @param page page number (0-based)
     * @param size page size
     * @param sortDirectionStr sort direction string (ASC/DESC)
     * @return parsed SearchCriteriaDTO
     * @throws IllegalArgumentException if validation fails
     */
    public SearchCriteriaDTO parseSearchCriteria(
            String fromDateStr,
            String toDateStr,
            String location,
            String peopleStr,
            String eventsStr,
            String mood,
            Integer page,
            Integer size,
            String sortDirectionStr) {
        
        log.debug("Parsing search criteria: fromDate={}, toDate={}, location={}, people={}, events={}, mood={}, page={}, size={}, sort={}",
                fromDateStr, toDateStr, location, peopleStr, eventsStr, mood, page, size, sortDirectionStr);
        
        SearchCriteriaDTO.SearchCriteriaDTOBuilder builder = SearchCriteriaDTO.builder();
        
        // Parse dates
        LocalDateTime fromDate = parseDateTime(fromDateStr);
        LocalDateTime toDate = parseDateTime(toDateStr);
        
        // Validate date range
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("From date cannot be after to date");
        }
        
        builder.fromDate(fromDate)
               .toDate(toDate)
               .location(location)
               .mood(mood);
        
        // Parse lists
        if (peopleStr != null && !peopleStr.trim().isEmpty()) {
            List<String> people = parseCommaSeparatedList(peopleStr);
            builder.people(people);
        }
        
        if (eventsStr != null && !eventsStr.trim().isEmpty()) {
            List<String> events = parseCommaSeparatedList(eventsStr);
            builder.events(events);
        }
        
        // Set pagination parameters with defaults
        builder.page(page != null ? page : 0);
        builder.size(size != null ? size : 20);
        
        // Parse sort direction
        SortDirection sortDirection = SortDirection.fromString(sortDirectionStr);
        builder.sortDirection(sortDirection);
        
        SearchCriteriaDTO criteria = builder.build();
        
        log.info("Parsed search criteria: {}", criteria);
        return criteria;
    }
    
    /**
     * Parses a comma-separated string into a list of strings.
     * 
     * @param input comma-separated string
     * @return list of trimmed strings, empty list if input is null or empty
     */
    public List<String> parseCommaSeparatedList(String input) {
        if (input == null || input.trim().isEmpty()) {
            return List.of();
        }
        
        return Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .peek(this::validateListElement)
                .collect(Collectors.toList());
    }
    
    /**
     * Validates individual list elements.
     * 
     * @param element the element to validate
     * @throws IllegalArgumentException if element is invalid
     */
    private void validateListElement(String element) {
        if (element.length() > 50) {
            throw new IllegalArgumentException("List element cannot exceed 50 characters: " + element);
        }
    }
    
    /**
     * Parses a date-time string.
     * 
     * @param dateTimeStr date-time string in format yyyy-MM-dd'T'HH:mm:ss
     * @return LocalDateTime or null if parsing fails or input is null/empty
     */
    public LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            return null;
        }
        
        try {
            return LocalDateTime.parse(dateTimeStr.trim(), DATE_TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("Failed to parse date-time string: {}", dateTimeStr, e);
            throw new IllegalArgumentException("Invalid date-time format. Expected format: yyyy-MM-dd'T'HH:mm:ss", e);
        }
    }
    
    /**
     * Validates search criteria.
     * 
     * @param criteria search criteria to validate
     * @throws IllegalArgumentException if criteria is invalid
     */
    public void validateSearchCriteria(SearchCriteriaDTO criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Search criteria cannot be null");
        }
        
        // Validate date range
        if (criteria.getFromDate() != null && criteria.getToDate() != null) {
            if (criteria.getFromDate().isAfter(criteria.getToDate())) {
                throw new IllegalArgumentException("From date cannot be after to date");
            }
        }
        
        // Validate pagination
        if (criteria.getPage() < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        
        if (criteria.getSize() <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        
        if (criteria.getSize() > 100) {
            throw new IllegalArgumentException("Page size cannot exceed 100");
        }
        
        // Validate list elements
        if (criteria.getPeople() != null) {
            for (String person : criteria.getPeople()) {
                if (person.length() > 50) {
                    throw new IllegalArgumentException("Person name cannot exceed 50 characters: " + person);
                }
            }
        }
        
        if (criteria.getEvents() != null) {
            for (String event : criteria.getEvents()) {
                if (event.length() > 50) {
                    throw new IllegalArgumentException("Event keyword cannot exceed 50 characters: " + event);
                }
            }
        }
        
        // Validate that at least one search criteria is specified
        if (!criteria.hasCriteria()) {
            throw new IllegalArgumentException("At least one search criteria must be specified");
        }
    }
    
    /**
     * Parses search criteria from a SearchCriteriaDTO (for validation).
     * 
     * @param criteria search criteria DTO
     * @return validated SearchCriteriaDTO
     * @throws IllegalArgumentException if validation fails
     */
    public SearchCriteriaDTO parseAndValidate(SearchCriteriaDTO criteria) {
        validateSearchCriteria(criteria);
        return criteria;
    }
}