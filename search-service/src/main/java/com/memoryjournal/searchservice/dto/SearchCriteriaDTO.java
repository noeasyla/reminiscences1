package com.memoryjournal.searchservice.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for search criteria used in memory search operations.
 * Contains time, location, people, event, and mood filters with pagination and sorting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchCriteriaDTO {
    
    private LocalDateTime fromDate;
    
    private LocalDateTime toDate;
    
    @Size(max = 100, message = "Location cannot exceed 100 characters")
    private String location;
    
    @Builder.Default
    private List<String> people = new ArrayList<>();
    
    @Builder.Default
    private List<String> events = new ArrayList<>();
    
    @Size(max = 50, message = "Mood cannot exceed 50 characters")
    private String mood;
    
    @Builder.Default
    private Integer page = 0;
    
    @Builder.Default
    private Integer size = 20;
    
    @Builder.Default
    private SortDirection sortDirection = SortDirection.DESC;
    
    /**
     * Validates the search criteria.
     * @return true if criteria is valid, false otherwise
     */
    public boolean isValid() {
        // Validate date range if both dates are provided
        if (fromDate != null && toDate != null) {
            return !fromDate.isAfter(toDate);
        }
        return true;
    }
    
    /**
     * Checks if any search criteria is specified.
     * @return true if at least one search criteria is set
     */
    public boolean hasCriteria() {
        return fromDate != null || toDate != null || location != null || 
               (people != null && !people.isEmpty()) || 
               (events != null && !events.isEmpty()) || 
               mood != null;
    }
}