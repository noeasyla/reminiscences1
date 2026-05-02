package com.memoryjournal.memoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemoryCreateDTO {
    
    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;
    
    private String mood; // HAPPY, SAD, NEUTRAL, EXCITED, etc.
    
    private String feelings; // Free-text feelings description
    
    private BigDecimal latitude;
    
    private BigDecimal longitude;
    
    private String locationName;
    
    private LocalDateTime memoryDate;
    
    @Builder.Default
    private List<String> tagNames = new ArrayList<>();
    
    @Builder.Default
    private List<String> peopleNames = new ArrayList<>();
    
    // Note: Media files will be handled separately via multipart upload
    // This DTO is for the memory metadata only
}