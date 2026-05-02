package com.memoryjournal.mediaservice.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for media upload requests with optional metadata.
 * This is an optional DTO that can be used to provide additional metadata
 * during media upload, such as memory ID association.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaUploadRequestDTO {

    /**
     * Optional memory ID to associate the media with.
     * If provided, the media will be linked to this memory.
     */
    private UUID memoryId;

    /**
     * Optional title for the media file.
     */
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    /**
     * Optional description for the media file.
     */
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    /**
     * Optional tags for the media file (comma-separated).
     */
    @Size(max = 500, message = "Tags must not exceed 500 characters")
    private String tags;

    /**
     * Whether to generate thumbnail for images.
     * Defaults to true.
     */
    @Builder.Default
    private boolean generateThumbnail = true;

    /**
     * Whether to compress the media file.
     * Defaults to true for images, false for videos.
     */
    private Boolean compress;
}