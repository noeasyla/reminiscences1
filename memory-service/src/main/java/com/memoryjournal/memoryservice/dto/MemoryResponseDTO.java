package com.memoryjournal.memoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemoryResponseDTO {
    
    private UUID id;
    
    private UUID userId;
    
    private String description;
    
    private String mood; // HAPPY, SAD, NEUTRAL, EXCITED, etc.
    
    private String feelings; // Free-text feelings description
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
    
    private String locationName;
    
    private LocalDateTime memoryDate;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private boolean isDeleted;
    
    @Builder.Default
    private List<MediaFileResponseDTO> mediaFiles = new ArrayList<>();
    
    @Builder.Default
    private List<TagResponseDTO> tags = new ArrayList<>();
    
    @Builder.Default
    private List<PersonResponseDTO> people = new ArrayList<>();
}