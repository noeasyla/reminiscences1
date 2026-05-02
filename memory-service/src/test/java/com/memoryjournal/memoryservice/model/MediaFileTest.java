package com.memoryjournal.memoryservice.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MediaFileTest {

    @Test
    void testMediaFileCreation() {
        // Given
        UUID userId = UUID.randomUUID();
        Memory memory = Memory.builder()
                .userId(userId)
                .description("Test memory")
                .memoryDate(LocalDateTime.now())
                .build();
        
        LocalDateTime uploadedAt = LocalDateTime.now();
        
        // When
        MediaFile mediaFile = MediaFile.builder()
                .userId(userId)
                .memory(memory)
                .fileName("photo.jpg")
                .filePath("/uploads/photo.jpg")
                .fileType("IMAGE")
                .fileSize(2048L)
                .mimeType("image/jpeg")
                .storageProvider("LOCAL")
                .storageKey("photo123")
                .uploadedAt(uploadedAt)
                .build();
        
        // Then
        assertNotNull(mediaFile);
        assertEquals(userId, mediaFile.getUserId());
        assertEquals(memory, mediaFile.getMemory());
        assertEquals("photo.jpg", mediaFile.getFileName());
        assertEquals("/uploads/photo.jpg", mediaFile.getFilePath());
        assertEquals("IMAGE", mediaFile.getFileType());
        assertEquals(2048L, mediaFile.getFileSize());
        assertEquals("image/jpeg", mediaFile.getMimeType());
        assertEquals("LOCAL", mediaFile.getStorageProvider());
        assertEquals("photo123", mediaFile.getStorageKey());
        assertEquals(uploadedAt, mediaFile.getUploadedAt());
        assertFalse(mediaFile.isDeleted());
    }

    @Test
    void testStaticCreateMethod() {
        // Given
        UUID userId = UUID.randomUUID();
        Memory memory = Memory.builder()
                .userId(userId)
                .description("Test memory")
                .memoryDate(LocalDateTime.now())
                .build();
        
        // When
        MediaFile mediaFile = MediaFile.create(
                userId,
                memory,
                "video.mp4",
                "/uploads/video.mp4",
                "VIDEO",
                10485760L,
                "video/mp4",
                "S3",
                "video123"
        );
        
        // Then
        assertNotNull(mediaFile);
        assertEquals(userId, mediaFile.getUserId());
        assertEquals(memory, mediaFile.getMemory());
        assertEquals("video.mp4", mediaFile.getFileName());
        assertEquals("/uploads/video.mp4", mediaFile.getFilePath());
        assertEquals("VIDEO", mediaFile.getFileType());
        assertEquals(10485760L, mediaFile.getFileSize());
        assertEquals("video/mp4", mediaFile.getMimeType());
        assertEquals("S3", mediaFile.getStorageProvider());
        assertEquals("video123", mediaFile.getStorageKey());
        assertNotNull(mediaFile.getUploadedAt());
        assertFalse(mediaFile.isDeleted());
    }

    @Test
    void testBelongsToUser() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        
        MediaFile mediaFile = MediaFile.builder()
                .userId(userId)
                .fileName("test.jpg")
                .filePath("/test.jpg")
                .fileType("IMAGE")
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider("LOCAL")
                .storageKey("test123")
                .uploadedAt(LocalDateTime.now())
                .build();
        
        // Then
        assertTrue(mediaFile.belongsToUser(userId));
        assertFalse(mediaFile.belongsToUser(otherUserId));
    }

    @Test
    void testSoftDeleteAndRestore() {
        // Given
        MediaFile mediaFile = MediaFile.builder()
                .userId(UUID.randomUUID())
                .fileName("test.jpg")
                .filePath("/test.jpg")
                .fileType("IMAGE")
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider("LOCAL")
                .storageKey("test123")
                .uploadedAt(LocalDateTime.now())
                .build();
        
        // Initially not deleted
        assertFalse(mediaFile.isDeleted());
        
        // When soft deleting
        mediaFile.softDelete();
        
        // Then
        assertTrue(mediaFile.isDeleted());
        
        // When restoring
        mediaFile.restore();
        
        // Then
        assertFalse(mediaFile.isDeleted());
    }
}