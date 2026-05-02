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
public class PersonResponseDTO {
    
    private UUID id;
    
    private UUID userId;
    
    private String personName;
    
    private String relationship; // FRIEND, FAMILY, COLLEAGUE, etc.
    
    private LocalDateTime createdAt;
}