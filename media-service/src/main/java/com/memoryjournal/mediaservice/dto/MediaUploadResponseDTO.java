package com.memoryjournal.mediaservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for media upload responses.
 * Contains information about successfully uploaded media files.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaUploadResponseDTO {

    private UUID mediaId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String mimeType;
    private LocalDateTime uploadedAt;
    private String fileUrl;
    private String thumbnailUrl;
    private String message;

    /**
     * Creates a MediaUploadResponseDTO from a MediaFile entity.
     *
     * @param mediaFile The MediaFile entity
     * @param baseUrl The base URL for generating file URLs
     * @return MediaUploadResponseDTO
     */
    public static MediaUploadResponseDTO fromEntity(MediaFile mediaFile, String baseUrl) {
        return MediaUploadResponseDTO.builder()
                .mediaId(mediaFile.getId())
                .fileName(mediaFile.getFileName())
                .fileType(mediaFile.getFileType().name())
                .fileSize(mediaFile.getFileSize())
                .mimeType(mediaFile.getMimeType())
                .uploadedAt(mediaFile.getUploadedAt())
                .fileUrl(String.format("%s/api/media/%s/stream", baseUrl, mediaFile.getId()))
                .thumbnailUrl(mediaFile.isImage() ? 
                    String.format("%s/api/media/%s/thumbnail", baseUrl, mediaFile.getId()) : null)
                .message("File uploaded successfully")
                .build();
    }
}