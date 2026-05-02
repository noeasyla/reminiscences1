package com.memoryjournal.mediaservice.controller;

import com.memoryjournal.common.dto.SuccessResponse;
import com.memoryjournal.mediaservice.dto.MediaResponseDTO;
import com.memoryjournal.mediaservice.dto.MediaUploadRequestDTO;
import com.memoryjournal.mediaservice.dto.MediaUploadResponseDTO;
import com.memoryjournal.mediaservice.model.MediaFile;
import com.memoryjournal.mediaservice.service.MediaService;
import com.memoryjournal.mediaservice.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * REST controller for media operations.
 * Provides endpoints for uploading, retrieving, streaming, and deleting media files.
 * 
 * Validates: Requirements 3.1, 3.2, 3.3, 3.4, 6.5
 */
@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Media Controller", description = "Endpoints for media file upload, retrieval, streaming, and deletion")
public class MediaController {

    private final MediaService mediaService;
    private final SecurityUtil securityUtil;

    /**
     * Upload a media file.
     *
     * @param file the media file to upload
     * @return the uploaded media information
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload media file", description = "Uploads a media file (image or video)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Media uploaded successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid file"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "413", description = "File too large")
    })
    public ResponseEntity<SuccessResponse<MediaUploadResponseDTO>> uploadMedia(
            @Parameter(description = "Media file to upload", required = true)
            @RequestParam("file") MultipartFile file) {
        
        log.info("Uploading media file: {}", file.getOriginalFilename());
        UUID userId = securityUtil.getCurrentUserId();
        
        MediaFile uploadedMedia = mediaService.uploadMedia(userId.toString(), file);
        
        // Create response DTO
        // Note: In a real implementation, we would get the base URL from request or configuration
        String baseUrl = "http://localhost:8080"; // This should be configurable
        MediaUploadResponseDTO responseDTO = MediaUploadResponseDTO.fromEntity(uploadedMedia, baseUrl);
        
        SuccessResponse<MediaUploadResponseDTO> response = new SuccessResponse<>(
                HttpStatus.CREATED.value(),
                "Media uploaded successfully",
                responseDTO
        );
        
        log.info("Media uploaded with ID: {}", uploadedMedia.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Upload a media file for a specific memory.
     *
     * @param memoryId the memory ID to associate with
     * @param file the media file to upload
     * @return the uploaded media information
     */
    @PostMapping(value = "/memory/{memoryId}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload media file for memory", description = "Uploads a media file and associates it with a specific memory")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Media uploaded successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid file or memory ID"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "404", description = "Memory not found"),
        @ApiResponse(responseCode = "413", description = "File too large")
    })
    public ResponseEntity<SuccessResponse<MediaUploadResponseDTO>> uploadMediaForMemory(
            @Parameter(description = "Memory ID to associate with", required = true)
            @PathVariable UUID memoryId,
            @Parameter(description = "Media file to upload", required = true)
            @RequestParam("file") MultipartFile file) {
        
        log.info("Uploading media file for memory {}: {}", memoryId, file.getOriginalFilename());
        UUID userId = securityUtil.getCurrentUserId();
        
        MediaFile uploadedMedia = mediaService.uploadMediaForMemory(
                userId.toString(), 
                memoryId.toString(), 
                file);
        
        // Create response DTO
        String baseUrl = "http://localhost:8080"; // This should be configurable
        MediaUploadResponseDTO responseDTO = MediaUploadResponseDTO.fromEntity(uploadedMedia, baseUrl);
        
        SuccessResponse<MediaUploadResponseDTO> response = new SuccessResponse<>(
                HttpStatus.CREATED.value(),
                "Media uploaded for memory successfully",
                responseDTO
        );
        
        log.info("Media uploaded for memory {} with ID: {}", memoryId, uploadedMedia.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get media metadata by ID.
     *
     * @param id the media ID
     * @return the media metadata
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get media by ID", description = "Retrieves media metadata by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Media retrieved successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - media belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<SuccessResponse<MediaResponseDTO>> getMedia(
            @Parameter(description = "Media ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Getting media with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        MediaFile mediaFile = mediaService.getMedia(userId.toString(), id.toString());
        
        // Create response DTO with URLs
        String baseUrl = "http://localhost:8080"; // This should be configurable
        MediaResponseDTO responseDTO = MediaResponseDTO.fromEntityWithUrls(mediaFile, baseUrl);
        
        SuccessResponse<MediaResponseDTO> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Media retrieved successfully",
                responseDTO
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Stream media content by ID.
     *
     * @param id the media ID
     * @return the media content as a stream
     */
    @GetMapping("/{id}/stream")
    @Operation(summary = "Stream media content", description = "Streams media file content by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Media streamed successfully",
                     content = @Content(mediaType = "application/octet-stream")),
        @ApiResponse(responseCode = "206", description = "Partial content"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - media belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<Resource> streamMedia(
            @Parameter(description = "Media ID", required = true)
            @PathVariable UUID id,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {
        
        log.debug("Streaming media with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        Resource resource = mediaService.streamMedia(userId.toString(), id.toString());
        MediaFile mediaFile = mediaService.getMedia(userId.toString(), id.toString());
        
        // Set appropriate headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaService.getMediaType(mediaFile));
        headers.setContentLength(mediaFile.getFileSize());
        headers.set("Accept-Ranges", "bytes");
        headers.set("Content-Disposition", "inline; filename=\"" + mediaFile.getFileName() + "\"");
        
        // Handle range requests for partial content (for video streaming)
        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            // In a real implementation, we would parse the range header and return partial content
            // For now, we'll return the full content
            log.debug("Range request received: {}", rangeHeader);
        }
        
        log.debug("Media stream prepared: {}", id);
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    /**
     * Delete a media file (soft delete).
     *
     * @param id the media ID
     * @return success response
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete media", description = "Deletes a media file (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Media deleted successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - media belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<SuccessResponse<Void>> deleteMedia(
            @Parameter(description = "Media ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Deleting media with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        boolean deleted = mediaService.deleteMedia(userId.toString(), id.toString());
        
        SuccessResponse<Void> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Media deleted successfully",
                null
        );
        
        log.info("Media deleted with ID: {}", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Permanently delete a media file (hard delete).
     * This operation is irreversible and should be used with caution.
     *
     * @param id the media ID
     * @return success response
     */
    @DeleteMapping("/{id}/permanent")
    @Operation(summary = "Permanently delete media", description = "Permanently deletes a media file (hard delete, irreversible)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Media permanently deleted successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - media belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Media not found")
    })
    public ResponseEntity<SuccessResponse<Void>> permanentlyDeleteMedia(
            @Parameter(description = "Media ID", required = true)
            @PathVariable UUID id) {
        
        log.warn("Permanently deleting media with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        boolean deleted = mediaService.permanentlyDeleteMedia(userId.toString(), id.toString());
        
        SuccessResponse<Void> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Media permanently deleted successfully",
                null
        );
        
        log.warn("Media permanently deleted with ID: {}", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Get thumbnail for an image media file.
     *
     * @param id the media ID
     * @return the thumbnail image
     */
    @GetMapping("/{id}/thumbnail")
    @Operation(summary = "Get media thumbnail", description = "Retrieves thumbnail for an image media file")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Thumbnail retrieved successfully",
                     content = @Content(mediaType = "image/jpeg")),
        @ApiResponse(responseCode = "400", description = "Media is not an image"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - media belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Media not found or thumbnail not available")
    })
    public ResponseEntity<Resource> getThumbnail(
            @Parameter(description = "Media ID", required = true)
            @PathVariable UUID id) {
        
        log.debug("Getting thumbnail for media with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        // For now, we'll return the original file as thumbnail
        // In a real implementation, we would have a thumbnail generation service
        Resource resource = mediaService.streamMedia(userId.toString(), id.toString());
        MediaFile mediaFile = mediaService.getMedia(userId.toString(), id.toString());
        
        if (!mediaFile.isImage()) {
            log.warn("Media {} is not an image, cannot generate thumbnail", id);
            throw new IllegalArgumentException("Media is not an image");
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.set("Content-Disposition", "inline; filename=\"thumbnail_" + mediaFile.getFileName() + "\"");
        
        log.debug("Thumbnail prepared for media: {}", id);
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }
}