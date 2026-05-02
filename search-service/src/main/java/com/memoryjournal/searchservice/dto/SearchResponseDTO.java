package com.memoryjournal.searchservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * DTO for search response containing memory search results.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponseDTO {
    
    private UUID memoryId;
    
    private UUID userId;
    
    private String description;
    
    private String mood;
    
    private String feelings;
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
    
    private String locationName;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime memoryDate;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;
    
    @Builder.Default
    private List<String> tags = new ArrayList<>();
    
    @Builder.Default
    private List<String> people = new ArrayList<>();
    
    /**
     * Creates a SearchResponseDTO from a SearchMemory entity.
     *
     * @param searchMemory the search memory entity
     * @return SearchResponseDTO
     */
    public static SearchResponseDTO fromEntity(com.memoryjournal.searchservice.model.SearchMemory searchMemory) {
        if (searchMemory == null) {
            return null;
        }
        
        SearchResponseDTOBuilder builder = SearchResponseDTO.builder()
                .memoryId(searchMemory.getMemoryId())
                .userId(searchMemory.getUserId())
                .description(searchMemory.getDescription())
                .mood(searchMemory.getMood())
                .feelings(searchMemory.getFeelings())
                .latitude(searchMemory.getLatitude())
                .longitude(searchMemory.getLongitude())
                .locationName(searchMemory.getLocationName())
                .memoryDate(searchMemory.getMemoryDate())
                .createdAt(searchMemory.getCreatedAt())
                .updatedAt(searchMemory.getUpdatedAt());
        
        // Extract tag names
        if (searchMemory.getTags() != null) {
            List<String> tagNames = searchMemory.getTags().stream()
                    .map(com.memoryjournal.searchservice.model.SearchTag::getTagName)
                    .toList();
            builder.tags(tagNames);
        }
        
        // Extract people names
        if (searchMemory.getPeople() != null) {
            List<String> peopleNames = searchMemory.getPeople().stream()
                    .map(com.memoryjournal.searchservice.model.SearchPerson::getPersonName)
                    .toList();
            builder.people(peopleNames);
        }
        
        return builder.build();
    }
}