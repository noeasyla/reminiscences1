package com.memoryjournal.mediaservice.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MediaFileTest {

    @Test
    void testMediaFileCreation() {
        UUID userId = UUID.randomUUID();
        UUID memoryId = UUID.randomUUID();
        
        MediaFile mediaFile = MediaFile.builder()
                .userId(userId)
                .memoryId(memoryId)
                .fileName("test-image.jpg")
                .filePath("/uploads/test-image.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/test-image.jpg")
                .uploadedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();
        
        assertNotNull(mediaFile);
        assertEquals(userId, mediaFile.getUserId());
        assertEquals(memoryId, mediaFile.getMemoryId());
        assertEquals("test-image.jpg", mediaFile.getFileName());
        assertEquals("/uploads/test-image.jpg", mediaFile.getFilePath());
        assertEquals(MediaFile.FileType.IMAGE, mediaFile.getFileType());
        assertEquals(1024L, mediaFile.getFileSize());
        assertEquals("image/jpeg", mediaFile.getMimeType());
        assertEquals(MediaFile.StorageProvider.LOCAL, mediaFile.getStorageProvider());
        assertEquals("local://uploads/test-image.jpg", mediaFile.getStorageKey());
        assertFalse(mediaFile.isDeleted());
    }

    @Test
    void testFileTypeEnumValues() {
        assertEquals("IMAGE", MediaFile.FileType.IMAGE.name());
        assertEquals("VIDEO", MediaFile.FileType.VIDEO.name());
    }

    @Test
    void testStorageProviderEnumValues() {
        assertEquals("LOCAL", MediaFile.StorageProvider.LOCAL.name());
        assertEquals("S3", MediaFile.StorageProvider.S3.name());
        assertEquals("AZURE_BLOB", MediaFile.StorageProvider.AZURE_BLOB.name());
        assertEquals("GOOGLE_CLOUD_STORAGE", MediaFile.StorageProvider.GOOGLE_CLOUD_STORAGE.name());
    }

    @Test
    void testMediaFileEquality() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        
        MediaFile mediaFile1 = MediaFile.builder()
                .id(id)
                .userId(userId)
                .fileName("test.jpg")
                .filePath("/uploads/test.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/test.jpg")
                .build();
        
        MediaFile mediaFile2 = MediaFile.builder()
                .id(id)
                .userId(userId)
                .fileName("test.jpg")
                .filePath("/uploads/test.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/test.jpg")
                .build();
        
        assertEquals(mediaFile1, mediaFile2);
        assertEquals(mediaFile1.hashCode(), mediaFile2.hashCode());
    }

    @Test
    void testIsImage() {
        MediaFile imageFile = MediaFile.builder()
                .fileType(MediaFile.FileType.IMAGE)
                .build();
        
        MediaFile videoFile = MediaFile.builder()
                .fileType(MediaFile.FileType.VIDEO)
                .build();
        
        assertTrue(imageFile.isImage());
        assertFalse(videoFile.isImage());
    }

    @Test
    void testIsVideo() {
        MediaFile imageFile = MediaFile.builder()
                .fileType(MediaFile.FileType.IMAGE)
                .build();
        
        MediaFile videoFile = MediaFile.builder()
                .fileType(MediaFile.FileType.VIDEO)
                .build();
        
        assertFalse(imageFile.isVideo());
        assertTrue(videoFile.isVideo());
    }

    @Test
    void testIsStoredLocally() {
        MediaFile localFile = MediaFile.builder()
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .build();
        
        MediaFile cloudFile = MediaFile.builder()
                .storageProvider(MediaFile.StorageProvider.S3)
                .build();
        
        assertTrue(localFile.isStoredLocally());
        assertFalse(cloudFile.isStoredLocally());
    }

    @Test
    void testIsStoredInCloud() {
        MediaFile localFile = MediaFile.builder()
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .build();
        
        MediaFile cloudFile = MediaFile.builder()
                .storageProvider(MediaFile.StorageProvider.S3)
                .build();
        
        assertFalse(localFile.isStoredInCloud());
        assertTrue(cloudFile.isStoredInCloud());
    }

    @Test
    void testGetFileExtension() {
        MediaFile jpgFile = MediaFile.builder()
                .fileName("test-image.jpg")
                .build();
        
        MediaFile mp4File = MediaFile.builder()
                .fileName("video.mp4")
                .build();
        
        MediaFile noExtensionFile = MediaFile.builder()
                .fileName("testfile")
                .build();
        
        MediaFile emptyFileName = MediaFile.builder()
                .fileName("")
                .build();
        
        MediaFile nullFileName = MediaFile.builder()
                .fileName(null)
                .build();
        
        assertEquals("jpg", jpgFile.getFileExtension());
        assertEquals("mp4", mp4File.getFileExtension());
        assertEquals("", noExtensionFile.getFileExtension());
        assertEquals("", emptyFileName.getFileExtension());
        assertEquals("", nullFileName.getFileExtension());
    }

    @Test
    void testGetFileNameWithoutExtension() {
        MediaFile jpgFile = MediaFile.builder()
                .fileName("test-image.jpg")
                .build();
        
        MediaFile mp4File = MediaFile.builder()
                .fileName("video.mp4")
                .build();
        
        MediaFile noExtensionFile = MediaFile.builder()
                .fileName("testfile")
                .build();
        
        MediaFile multipleDotsFile = MediaFile.builder()
                .fileName("archive.tar.gz")
                .build();
        
        assertEquals("test-image", jpgFile.getFileNameWithoutExtension());
        assertEquals("video", mp4File.getFileNameWithoutExtension());
        assertEquals("testfile", noExtensionFile.getFileNameWithoutExtension());
        assertEquals("archive.tar", multipleDotsFile.getFileNameWithoutExtension());
    }

    @Test
    void testMarkAsDeleted() {
        MediaFile mediaFile = MediaFile.builder()
                .isDeleted(false)
                .build();
        
        assertFalse(mediaFile.isDeleted());
        mediaFile.markAsDeleted();
        assertTrue(mediaFile.isDeleted());
    }
}