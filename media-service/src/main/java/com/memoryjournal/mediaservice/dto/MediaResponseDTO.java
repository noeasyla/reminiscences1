package com.memoryjournal.mediaservice.dto;

import com.memoryjournal.mediaservice.model.MediaFile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for media file responses.
 * Contains simplified media file information for API responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaResponseDTO {

    private UUID id;
    private UUID userId;
    private UUID memoryId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String mimeType;
    private String storageProvider;
    private String storageKey;
    private LocalDateTime uploadedAt;
    private String fileUrl;
    private String thumbnailUrl;

    /**
     * Creates a MediaResponseDTO from a MediaFile entity.
     *
     * @param mediaFile The MediaFile entity
     * @return MediaResponseDTO
     */
    public static MediaResponseDTO fromEntity(MediaFile mediaFile) {
        return MediaResponseDTO.builder()
                .id(mediaFile.getId())
                .userId(mediaFile.getUserId())
                .memoryId(mediaFile.getMemoryId())
                .fileName(mediaFile.getFileName())
                .fileType(mediaFile.getFileType().name())
                .fileSize(mediaFile.getFileSize())
                .mimeType(mediaFile.getMimeType())
                .storageProvider(mediaFile.getStorageProvider().name())
                .storageKey(mediaFile.getStorageKey())
                .uploadedAt(mediaFile.getUploadedAt())
                .build();
    }

    /**
     * Creates a MediaResponseDTO from a MediaFile entity with URLs.
     *
     * @param mediaFile The MediaFile entity
     * @param baseUrl The base URL for generating file URLs
     * @return MediaResponseDTO with file URLs
     */
    public static MediaResponseDTO fromEntityWithUrls(MediaFile mediaFile, String baseUrl) {
        MediaResponseDTO dto = fromEntity(mediaFile);
        
        // Generate file URL
        dto.setFileUrl(generateFileUrl(mediaFile, baseUrl));
        
        // Generate thumbnail URL (if applicable)
        if (mediaFile.isImage()) {
            dto.setThumbnailUrl(generateThumbnailUrl(mediaFile, baseUrl));
        }
        
        return dto;
    }

    /**
     * Generates a file URL for a media file.
     *
     * @param mediaFile The media file
     * @param baseUrl The base URL
     * @return File URL
     */
    private static String generateFileUrl(MediaFile mediaFile, String baseUrl) {
        return String.format("%s/api/media/%s/stream", baseUrl, mediaFile.getId());
    }

    /**
     * Generates a thumbnail URL for an image file.
     *
     * @param mediaFile The media file
     * @param baseUrl The base URL
     * @return Thumbnail URL
     */
    private static String generateThumbnailUrl(MediaFile mediaFile, String baseUrl) {
        return String.format("%s/api/media/%s/thumbnail", baseUrl, mediaFile.getId());
    }
}