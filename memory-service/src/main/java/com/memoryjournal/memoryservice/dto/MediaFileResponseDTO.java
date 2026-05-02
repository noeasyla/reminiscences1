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
public class MediaFileResponseDTO {
    
    private UUID id;
    
    private UUID userId;
    
    private UUID memoryId;
    
    private String fileName;
    
    private String filePath;
    
    private String fileType; // IMAGE, VIDEO
    
    private Long fileSize;
    
    private String mimeType;
    
    private String storageProvider; // LOCAL, S3, etc.
    
    private String storageKey;
    
    private LocalDateTime uploadedAt;
    
    private boolean isDeleted;
}