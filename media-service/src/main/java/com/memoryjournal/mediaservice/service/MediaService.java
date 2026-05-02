package com.memoryjournal.mediaservice.service;

import com.memoryjournal.mediaservice.exception.InvalidMediaException;
import com.memoryjournal.mediaservice.model.MediaFile;
import com.memoryjournal.mediaservice.repository.MediaRepository;
import com.memoryjournal.mediaservice.storage.StorageException;
import com.memoryjournal.mediaservice.storage.StorageService;
import com.memoryjournal.mediaservice.storage.StorageServiceFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for handling media file operations including upload, retrieval, streaming, and deletion.
 * 
 * Validates: Requirements 3.3, 3.4, 3.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MediaService {

    private final MediaRepository mediaRepository;
    private final MediaValidator mediaValidator;
    private final StorageServiceFactory storageServiceFactory;

    /**
     * Uploads a media file with validation and stores it.
     * 
     * @param userId The ID of the user uploading the file
     * @param file The file to upload
     * @return The created MediaFile entity
     * @throws InvalidMediaException if file validation fails
     * @throws StorageException if storage operation fails
     */
    @Transactional
    public MediaFile uploadMedia(String userId, MultipartFile file) throws InvalidMediaException, StorageException {
        log.info("Uploading media file for user {}: {}", userId, file.getOriginalFilename());
        
        // Validate the file
        MediaFile.FileType fileType = mediaValidator.detectFileType(file);
        if (fileType == MediaFile.FileType.IMAGE) {
            mediaValidator.validateImage(file);
        } else if (fileType == MediaFile.FileType.VIDEO) {
            mediaValidator.validateVideo(file);
        }
        
        // Create MediaFile entity
        MediaFile mediaFile = MediaFile.builder()
                .userId(UUID.fromString(userId))
                .fileName(file.getOriginalFilename())
                .fileType(fileType)
                .fileSize(file.getSize())
                .mimeType(file.getContentType())
                .uploadedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        
        // Get storage service and store file
        StorageService storageService = storageServiceFactory.getDefaultStorageService();
        String storageKey = storageService.storeFile(file, mediaFile);
        mediaFile.setStorageKey(storageKey);
        mediaFile.setStorageProvider(storageService.getStorageProvider());
        
        // Generate file path (for local storage, this would be the relative path)
        String filePath = generateFilePath(mediaFile);
        mediaFile.setFilePath(filePath);
        
        // Save to database
        MediaFile savedMediaFile = mediaRepository.save(mediaFile);
        
        log.info("Media file uploaded successfully: {} (ID: {})", 
                file.getOriginalFilename(), savedMediaFile.getId());
        
        return savedMediaFile;
    }

    /**
     * Uploads a media file and associates it with a memory.
     * 
     * @param userId The ID of the user uploading the file
     * @param memoryId The ID of the memory to associate with
     * @param file The file to upload
     * @return The created MediaFile entity
     * @throws InvalidMediaException if file validation fails
     * @throws StorageException if storage operation fails
     */
    @Transactional
    public MediaFile uploadMediaForMemory(String userId, String memoryId, MultipartFile file) 
            throws InvalidMediaException, StorageException {
        log.info("Uploading media file for user {} and memory {}: {}", 
                userId, memoryId, file.getOriginalFilename());
        
        // Validate the file
        MediaFile.FileType fileType = mediaValidator.detectFileType(file);
        if (fileType == MediaFile.FileType.IMAGE) {
            mediaValidator.validateImage(file);
        } else if (fileType == MediaFile.FileType.VIDEO) {
            mediaValidator.validateVideo(file);
        }
        
        // Create MediaFile entity with memoryId
        MediaFile mediaFile = MediaFile.builder()
                .userId(UUID.fromString(userId))
                .memoryId(UUID.fromString(memoryId))
                .fileName(file.getOriginalFilename())
                .fileType(fileType)
                .fileSize(file.getSize())
                .mimeType(file.getContentType())
                .uploadedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        
        // Get storage service and store file
        StorageService storageService = storageServiceFactory.getDefaultStorageService();
        String storageKey = storageService.storeFile(file, mediaFile);
        mediaFile.setStorageKey(storageKey);
        mediaFile.setStorageProvider(storageService.getStorageProvider());
        
        // Generate file path (for local storage, this would be the relative path)
        String filePath = generateFilePath(mediaFile);
        mediaFile.setFilePath(filePath);
        
        // Save to database
        MediaFile savedMediaFile = mediaRepository.save(mediaFile);
        
        log.info("Media file uploaded for memory: {} (ID: {})", 
                file.getOriginalFilename(), savedMediaFile.getId());
        
        return savedMediaFile;
    }

    /**
     * Retrieves media metadata by ID.
     * 
     * @param userId The ID of the user requesting the media
     * @param mediaId The ID of the media file
     * @return The MediaFile entity
     * @throws IllegalArgumentException if media not found or user not authorized
     */
    public MediaFile getMedia(String userId, String mediaId) {
        log.debug("Retrieving media metadata for user {}: {}", userId, mediaId);
        
        UUID mediaUuid = UUID.fromString(mediaId);
        UUID userUuid = UUID.fromString(userId);
        
        Optional<MediaFile> mediaFileOpt = mediaRepository.findById(mediaUuid);
        
        if (mediaFileOpt.isEmpty()) {
            log.warn("Media file not found: {}", mediaId);
            throw new IllegalArgumentException("Media file not found: " + mediaId);
        }
        
        MediaFile mediaFile = mediaFileOpt.get();
        
        // Check authorization
        if (!mediaFile.getUserId().equals(userUuid)) {
            log.warn("User {} not authorized to access media file {}", userId, mediaId);
            throw new IllegalArgumentException("Not authorized to access media file");
        }
        
        // Check if deleted
        if (mediaFile.isDeleted()) {
            log.warn("Media file is deleted: {}", mediaId);
            throw new IllegalArgumentException("Media file is deleted: " + mediaId);
        }
        
        log.debug("Media metadata retrieved: {}", mediaId);
        return mediaFile;
    }

    /**
     * Streams media content by ID.
     * 
     * @param userId The ID of the user requesting the media
     * @param mediaId The ID of the media file
     * @return Resource containing the media content
     * @throws IllegalArgumentException if media not found or user not authorized
     * @throws StorageException if storage operation fails
     */
    public Resource streamMedia(String userId, String mediaId) throws StorageException {
        log.debug("Streaming media for user {}: {}", userId, mediaId);
        
        MediaFile mediaFile = getMedia(userId, mediaId);
        
        // Get storage service
        StorageService storageService = storageServiceFactory.getStorageServiceForMediaFile(mediaFile);
        
        // Retrieve file from storage
        InputStream inputStream = storageService.retrieveFile(mediaFile.getStorageKey(), mediaFile);
        
        log.debug("Media stream prepared: {}", mediaId);
        return new InputStreamResource(inputStream);
    }

    /**
     * Deletes a media file (soft delete).
     * 
     * @param userId The ID of the user deleting the file
     * @param mediaId The ID of the media file
     * @return true if deletion was successful, false otherwise
     * @throws IllegalArgumentException if media not found or user not authorized
     * @throws StorageException if storage operation fails
     */
    @Transactional
    public boolean deleteMedia(String userId, String mediaId) throws StorageException {
        log.info("Deleting media for user {}: {}", userId, mediaId);
        
        MediaFile mediaFile = getMedia(userId, mediaId);
        
        // Get storage service
        StorageService storageService = storageServiceFactory.getStorageServiceForMediaFile(mediaFile);
        
        // Delete from storage (optional - could keep for backup)
        boolean storageDeleted = storageService.deleteFile(mediaFile.getStorageKey(), mediaFile);
        
        if (!storageDeleted) {
            log.warn("Failed to delete media file from storage: {}", mediaId);
            // Continue with soft delete anyway
        }
        
        // Soft delete from database
        mediaFile.markAsDeleted();
        mediaRepository.save(mediaFile);
        
        log.info("Media file deleted: {}", mediaId);
        return true;
    }

    /**
     * Permanently deletes a media file (hard delete).
     * Should be used with caution, typically for cleanup operations.
     * 
     * @param userId The ID of the user deleting the file
     * @param mediaId The ID of the media file
     * @return true if deletion was successful, false otherwise
     * @throws IllegalArgumentException if media not found or user not authorized
     * @throws StorageException if storage operation fails
     */
    @Transactional
    public boolean permanentlyDeleteMedia(String userId, String mediaId) throws StorageException {
        log.info("Permanently deleting media for user {}: {}", userId, mediaId);
        
        MediaFile mediaFile = getMedia(userId, mediaId);
        
        // Get storage service
        StorageService storageService = storageServiceFactory.getStorageServiceForMediaFile(mediaFile);
        
        // Delete from storage
        boolean storageDeleted = storageService.deleteFile(mediaFile.getStorageKey(), mediaFile);
        
        if (!storageDeleted) {
            log.warn("Failed to delete media file from storage: {}", mediaId);
            // Continue with database deletion anyway
        }
        
        // Delete from database
        mediaRepository.delete(mediaFile);
        
        log.info("Media file permanently deleted: {}", mediaId);
        return true;
    }

    /**
     * Gets the media type for a media file.
     * 
     * @param mediaFile The media file
     * @return MediaType for the file
     */
    public MediaType getMediaType(MediaFile mediaFile) {
        if (mediaFile.getMimeType() != null) {
            return MediaType.parseMediaType(mediaFile.getMimeType());
        }
        
        // Fallback based on file type
        if (mediaFile.isImage()) {
            return MediaType.IMAGE_JPEG;
        } else if (mediaFile.isVideo()) {
            return MediaType.valueOf("video/mp4");
        }
        
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    /**
     * Generates a file path for a media file.
     * 
     * @param mediaFile The media file
     * @return Generated file path
     */
    private String generateFilePath(MediaFile mediaFile) {
        // For local storage, use a path like: /uploads/{userId}/{filename}
        // For cloud storage, this might be the full URL or path
        if (mediaFile.isStoredLocally()) {
            return String.format("/uploads/%s/%s", 
                    mediaFile.getUserId(), 
                    mediaFile.getFileName());
        } else {
            // For cloud storage, use the storage key
            return mediaFile.getStorageKey();
        }
    }
}