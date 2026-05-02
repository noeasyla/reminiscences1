package com.memoryjournal.memoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TagResponseDTO {
    
    private UUID id;
    
    private UUID userId;
    
    private String tagName;
    
    private String tagType; // EVENT, CATEGORY, THEME, etc.
    
    private LocalDateTime createdAt;
}