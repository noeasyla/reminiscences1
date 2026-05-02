package com.memoryjournal.mediaservice.service;

import com.memoryjournal.mediaservice.exception.InvalidMediaException;
import com.memoryjournal.mediaservice.model.MediaFile;
import com.memoryjournal.mediaservice.repository.MediaRepository;
import com.memoryjournal.mediaservice.storage.StorageException;
import com.memoryjournal.mediaservice.storage.StorageService;
import com.memoryjournal.mediaservice.storage.StorageServiceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MediaService.
 * 
 * These tests mock dependencies to test the service in isolation.
 * 
 * Validates: Requirements 7.1, 7.2
 * - 7.1: Test suite includes unit tests covering normal operation
 * - 7.2: Test suite includes unit tests covering edge cases and error conditions
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MediaService Unit Tests")
class MediaServiceTest {

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private MediaValidator mediaValidator;

    @Mock
    private StorageServiceFactory storageServiceFactory;

    @Mock
    private StorageService storageService;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private MediaService mediaService;

    private static final String TEST_USER_ID = "550e8400-e29b-41d4-a716-446655440000";
    private static final String TEST_MEMORY_ID = "660e8400-e29b-41d4-a716-446655440000";
    private static final String TEST_MEDIA_ID = "770e8400-e29b-41d4-a716-446655440000";
    private static final String TEST_FILENAME = "test-image.jpg";
    private static final String TEST_MIME_TYPE = "image/jpeg";
    private static final long TEST_FILE_SIZE = 1024L;
    private static final String TEST_STORAGE_KEY = "local://uploads/test-file.jpg";

    private UUID testUserId;
    private UUID testMemoryId;
    private UUID testMediaId;

    @BeforeEach
    void setUp() {
        testUserId = UUID.fromString(TEST_USER_ID);
        testMemoryId = UUID.fromString(TEST_MEMORY_ID);
        testMediaId = UUID.fromString(TEST_MEDIA_ID);
    }

    @Nested
    @DisplayName("Upload Media Tests")
    class UploadMediaTests {

        @Test
        @DisplayName("Upload media with valid image file should return saved media file")
        void uploadMedia_ValidImageFile_ReturnsSavedMediaFile() throws InvalidMediaException, StorageException {
            // Given
            when(multipartFile.getOriginalFilename()).thenReturn(TEST_FILENAME);
            when(multipartFile.getSize()).thenReturn(TEST_FILE_SIZE);
            when(multipartFile.getContentType()).thenReturn(TEST_MIME_TYPE);
            
            when(mediaValidator.detectFileType(multipartFile)).thenReturn(MediaFile.FileType.IMAGE);
            doNothing().when(mediaValidator).validateImage(multipartFile);
            
            when(storageServiceFactory.getDefaultStorageService()).thenReturn(storageService);
            when(storageService.getStorageProvider()).thenReturn(MediaFile.StorageProvider.LOCAL);
            when(storageService.storeFile(any(MultipartFile.class), any(MediaFile.class)))
                    .thenReturn(TEST_STORAGE_KEY);
            
            MediaFile savedMediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .fileType(MediaFile.FileType.IMAGE)
                    .fileSize(TEST_FILE_SIZE)
                    .mimeType(TEST_MIME_TYPE)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .uploadedAt(LocalDateTime.now())
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.save(any(MediaFile.class))).thenReturn(savedMediaFile);

            // When
            MediaFile result = mediaService.uploadMedia(TEST_USER_ID, multipartFile);

            // Then
            assertNotNull(result);
            assertEquals(testMediaId, result.getId());
            assertEquals(testUserId, result.getUserId());
            assertEquals(TEST_FILENAME, result.getFileName());
            assertEquals(MediaFile.FileType.IMAGE, result.getFileType());
            assertEquals(TEST_FILE_SIZE, result.getFileSize());
            assertEquals(TEST_MIME_TYPE, result.getMimeType());
            assertEquals(MediaFile.StorageProvider.LOCAL, result.getStorageProvider());
            assertEquals(TEST_STORAGE_KEY, result.getStorageKey());
            assertFalse(result.isDeleted());

            verify(mediaValidator).detectFileType(multipartFile);
            verify(mediaValidator).validateImage(multipartFile);
            verify(storageServiceFactory).getDefaultStorageService();
            verify(storageService).storeFile(any(MultipartFile.class), any(MediaFile.class));
            verify(mediaRepository).save(any(MediaFile.class));
        }

        @Test
        @DisplayName("Upload media with valid video file should return saved media file")
        void uploadMedia_ValidVideoFile_ReturnsSavedMediaFile() throws InvalidMediaException, StorageException {
            // Given
            when(multipartFile.getOriginalFilename()).thenReturn("test-video.mp4");
            when(multipartFile.getSize()).thenReturn(2048L);
            when(multipartFile.getContentType()).thenReturn("video/mp4");
            
            when(mediaValidator.detectFileType(multipartFile)).thenReturn(MediaFile.FileType.VIDEO);
            doNothing().when(mediaValidator).validateVideo(multipartFile);
            
            when(storageServiceFactory.getDefaultStorageService()).thenReturn(storageService);
            when(storageService.getStorageProvider()).thenReturn(MediaFile.StorageProvider.LOCAL);
            when(storageService.storeFile(any(MultipartFile.class), any(MediaFile.class)))
                    .thenReturn("local://uploads/test-video.mp4");
            
            MediaFile savedMediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName("test-video.mp4")
                    .fileType(MediaFile.FileType.VIDEO)
                    .fileSize(2048L)
                    .mimeType("video/mp4")
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey("local://uploads/test-video.mp4")
                    .uploadedAt(LocalDateTime.now())
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.save(any(MediaFile.class))).thenReturn(savedMediaFile);

            // When
            MediaFile result = mediaService.uploadMedia(TEST_USER_ID, multipartFile);

            // Then
            assertNotNull(result);
            assertEquals(MediaFile.FileType.VIDEO, result.getFileType());
            assertEquals("video/mp4", result.getMimeType());

            verify(mediaValidator).detectFileType(multipartFile);
            verify(mediaValidator).validateVideo(multipartFile);
            verify(storageServiceFactory).getDefaultStorageService();
            verify(storageService).storeFile(any(MultipartFile.class), any(MediaFile.class));
            verify(mediaRepository).save(any(MediaFile.class));
        }

        @Test
        @DisplayName("Upload media with invalid file should throw InvalidMediaException")
        void uploadMedia_InvalidFile_ThrowsInvalidMediaException() throws InvalidMediaException {
            // Given
            when(multipartFile.getOriginalFilename()).thenReturn(TEST_FILENAME);
            when(mediaValidator.detectFileType(multipartFile)).thenReturn(MediaFile.FileType.IMAGE);
            doThrow(new InvalidMediaException("Invalid image format"))
                    .when(mediaValidator).validateImage(multipartFile);

            // When & Then
            InvalidMediaException exception = assertThrows(
                    InvalidMediaException.class,
                    () -> mediaService.uploadMedia(TEST_USER_ID, multipartFile)
            );
            
            assertTrue(exception.getMessage().contains("Invalid image format"));
            
            verify(mediaValidator).detectFileType(multipartFile);
            verify(mediaValidator).validateImage(multipartFile);
            verify(storageServiceFactory, never()).getDefaultStorageService();
            verify(storageService, never()).storeFile(any(MultipartFile.class), any(MediaFile.class));
            verify(mediaRepository, never()).save(any(MediaFile.class));
        }

        @Test
        @DisplayName("Upload media with storage failure should throw StorageException")
        void uploadMedia_StorageFailure_ThrowsStorageException() throws InvalidMediaException, StorageException {
            // Given
            when(multipartFile.getOriginalFilename()).thenReturn(TEST_FILENAME);
            when(multipartFile.getSize()).thenReturn(TEST_FILE_SIZE);
            when(multipartFile.getContentType()).thenReturn(TEST_MIME_TYPE);
            
            when(mediaValidator.detectFileType(multipartFile)).thenReturn(MediaFile.FileType.IMAGE);
            doNothing().when(mediaValidator).validateImage(multipartFile);
            
            when(storageServiceFactory.getDefaultStorageService()).thenReturn(storageService);
            when(storageService.storeFile(any(MultipartFile.class), any(MediaFile.class)))
                    .thenThrow(new StorageException("Storage failed"));

            // When & Then
            StorageException exception = assertThrows(
                    StorageException.class,
                    () -> mediaService.uploadMedia(TEST_USER_ID, multipartFile)
            );
            
            assertTrue(exception.getMessage().contains("Storage failed"));
            
            verify(mediaValidator).detectFileType(multipartFile);
            verify(mediaValidator).validateImage(multipartFile);
            verify(storageServiceFactory).getDefaultStorageService();
            verify(storageService).storeFile(any(MultipartFile.class), any(MediaFile.class));
            verify(mediaRepository, never()).save(any(MediaFile.class));
        }

        @Test
        @DisplayName("Upload media for memory should associate with memory")
        void uploadMediaForMemory_ValidFile_ReturnsMediaFileWithMemoryId() 
                throws InvalidMediaException, StorageException {
            // Given
            when(multipartFile.getOriginalFilename()).thenReturn(TEST_FILENAME);
            when(multipartFile.getSize()).thenReturn(TEST_FILE_SIZE);
            when(multipartFile.getContentType()).thenReturn(TEST_MIME_TYPE);
            
            when(mediaValidator.detectFileType(multipartFile)).thenReturn(MediaFile.FileType.IMAGE);
            doNothing().when(mediaValidator).validateImage(multipartFile);
            
            when(storageServiceFactory.getDefaultStorageService()).thenReturn(storageService);
            when(storageService.getStorageProvider()).thenReturn(MediaFile.StorageProvider.LOCAL);
            when(storageService.storeFile(any(MultipartFile.class), any(MediaFile.class)))
                    .thenReturn(TEST_STORAGE_KEY);
            
            MediaFile savedMediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .memoryId(testMemoryId)
                    .fileName(TEST_FILENAME)
                    .fileType(MediaFile.FileType.IMAGE)
                    .fileSize(TEST_FILE_SIZE)
                    .mimeType(TEST_MIME_TYPE)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .uploadedAt(LocalDateTime.now())
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.save(any(MediaFile.class))).thenReturn(savedMediaFile);

            // When
            MediaFile result = mediaService.uploadMediaForMemory(TEST_USER_ID, TEST_MEMORY_ID, multipartFile);

            // Then
            assertNotNull(result);
            assertEquals(testMemoryId, result.getMemoryId());
            assertEquals(testUserId, result.getUserId());

            verify(mediaValidator).detectFileType(multipartFile);
            verify(mediaValidator).validateImage(multipartFile);
            verify(storageServiceFactory).getDefaultStorageService();
            verify(storageService).storeFile(any(MultipartFile.class), any(MediaFile.class));
            verify(mediaRepository, times(1)).save(any(MediaFile.class)); // Called once
        }
    }

    @Nested
    @DisplayName("Get Media Tests")
    class GetMediaTests {

        @Test
        @DisplayName("Get media with valid ID and authorized user should return media file")
        void getMedia_ValidIdAndAuthorizedUser_ReturnsMediaFile() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .fileType(MediaFile.FileType.IMAGE)
                    .fileSize(TEST_FILE_SIZE)
                    .mimeType(TEST_MIME_TYPE)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .uploadedAt(LocalDateTime.now())
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));

            // When
            MediaFile result = mediaService.getMedia(TEST_USER_ID, TEST_MEDIA_ID);

            // Then
            assertNotNull(result);
            assertEquals(testMediaId, result.getId());
            assertEquals(testUserId, result.getUserId());
            assertFalse(result.isDeleted());

            verify(mediaRepository).findById(testMediaId);
        }

        @Test
        @DisplayName("Get media with non-existent ID should throw IllegalArgumentException")
        void getMedia_NonExistentId_ThrowsIllegalArgumentException() {
            // Given
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.empty());

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> mediaService.getMedia(TEST_USER_ID, TEST_MEDIA_ID)
            );
            
            assertTrue(exception.getMessage().contains("Media file not found"));
            
            verify(mediaRepository).findById(testMediaId);
        }

        @Test
        @DisplayName("Get media with unauthorized user should throw IllegalArgumentException")
        void getMedia_UnauthorizedUser_ThrowsIllegalArgumentException() {
            // Given
            String otherUserId = "880e8400-e29b-41d4-a716-446655440000";
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId) // Belongs to test user
                    .fileName(TEST_FILENAME)
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> mediaService.getMedia(otherUserId, TEST_MEDIA_ID)
            );
            
            assertTrue(exception.getMessage().contains("Not authorized"));
            
            verify(mediaRepository).findById(testMediaId);
        }

        @Test
        @DisplayName("Get media with deleted file should throw IllegalArgumentException")
        void getMedia_DeletedFile_ThrowsIllegalArgumentException() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .isDeleted(true) // Deleted file
                    .build();
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> mediaService.getMedia(TEST_USER_ID, TEST_MEDIA_ID)
            );
            
            assertTrue(exception.getMessage().contains("Media file is deleted"));
            
            verify(mediaRepository).findById(testMediaId);
        }
    }

    @Nested
    @DisplayName("Stream Media Tests")
    class StreamMediaTests {

        @Test
        @DisplayName("Stream media with valid file should return resource")
        void streamMedia_ValidFile_ReturnsResource() throws StorageException {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .fileType(MediaFile.FileType.IMAGE)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .isDeleted(false)
                    .build();
            
            InputStream mockInputStream = new ByteArrayInputStream("test image data".getBytes());
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));
            when(storageServiceFactory.getStorageServiceForMediaFile(mediaFile)).thenReturn(storageService);
            when(storageService.retrieveFile(TEST_STORAGE_KEY, mediaFile)).thenReturn(mockInputStream);

            // When
            Resource result = mediaService.streamMedia(TEST_USER_ID, TEST_MEDIA_ID);

            // Then
            assertNotNull(result);
            assertTrue(result.exists());

            verify(mediaRepository).findById(testMediaId);
            verify(storageServiceFactory).getStorageServiceForMediaFile(mediaFile);
            verify(storageService).retrieveFile(TEST_STORAGE_KEY, mediaFile);
        }

        @Test
        @DisplayName("Stream media with storage failure should throw StorageException")
        void streamMedia_StorageFailure_ThrowsStorageException() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));
            when(storageServiceFactory.getStorageServiceForMediaFile(mediaFile)).thenReturn(storageService);
            when(storageService.retrieveFile(TEST_STORAGE_KEY, mediaFile))
                    .thenThrow(new StorageException("Failed to retrieve file"));

            // When & Then
            StorageException exception = assertThrows(
                    StorageException.class,
                    () -> mediaService.streamMedia(TEST_USER_ID, TEST_MEDIA_ID)
            );
            
            assertTrue(exception.getMessage().contains("Failed to retrieve file"));
            
            verify(mediaRepository).findById(testMediaId);
            verify(storageServiceFactory).getStorageServiceForMediaFile(mediaFile);
            verify(storageService).retrieveFile(TEST_STORAGE_KEY, mediaFile);
        }
    }

    @Nested
    @DisplayName("Delete Media Tests")
    class DeleteMediaTests {

        @Test
        @DisplayName("Delete media with valid file should soft delete and return true")
        void deleteMedia_ValidFile_SoftDeletesAndReturnsTrue() throws StorageException {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));
            when(storageServiceFactory.getStorageServiceForMediaFile(mediaFile)).thenReturn(storageService);
            when(storageService.deleteFile(TEST_STORAGE_KEY, mediaFile)).thenReturn(true);
            when(mediaRepository.save(any(MediaFile.class))).thenReturn(mediaFile);

            // When
            boolean result = mediaService.deleteMedia(TEST_USER_ID, TEST_MEDIA_ID);

            // Then
            assertTrue(result);
            assertTrue(mediaFile.isDeleted()); // Should be marked as deleted

            verify(mediaRepository).findById(testMediaId);
            verify(storageServiceFactory).getStorageServiceForMediaFile(mediaFile);
            verify(storageService).deleteFile(TEST_STORAGE_KEY, mediaFile);
            verify(mediaRepository).save(mediaFile);
        }

        @Test
        @DisplayName("Delete media with storage deletion failure should still soft delete")
        void deleteMedia_StorageDeletionFailure_StillSoftDeletes() throws StorageException {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));
            when(storageServiceFactory.getStorageServiceForMediaFile(mediaFile)).thenReturn(storageService);
            when(storageService.deleteFile(TEST_STORAGE_KEY, mediaFile)).thenReturn(false); // Storage deletion fails
            when(mediaRepository.save(any(MediaFile.class))).thenReturn(mediaFile);

            // When
            boolean result = mediaService.deleteMedia(TEST_USER_ID, TEST_MEDIA_ID);

            // Then
            assertTrue(result); // Should still return true for soft delete
            assertTrue(mediaFile.isDeleted()); // Should be marked as deleted

            verify(mediaRepository).findById(testMediaId);
            verify(storageServiceFactory).getStorageServiceForMediaFile(mediaFile);
            verify(storageService).deleteFile(TEST_STORAGE_KEY, mediaFile);
            verify(mediaRepository).save(mediaFile);
        }

        @Test
        @DisplayName("Permanently delete media should delete from storage and database")
        void permanentlyDeleteMedia_ValidFile_DeletesCompletely() throws StorageException {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .id(testMediaId)
                    .userId(testUserId)
                    .fileName(TEST_FILENAME)
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey(TEST_STORAGE_KEY)
                    .isDeleted(false)
                    .build();
            
            when(mediaRepository.findById(testMediaId)).thenReturn(Optional.of(mediaFile));
            when(storageServiceFactory.getStorageServiceForMediaFile(mediaFile)).thenReturn(storageService);
            when(storageService.deleteFile(TEST_STORAGE_KEY, mediaFile)).thenReturn(true);

            // When
            boolean result = mediaService.permanentlyDeleteMedia(TEST_USER_ID, TEST_MEDIA_ID);

            // Then
            assertTrue(result);

            verify(mediaRepository).findById(testMediaId);
            verify(storageServiceFactory).getStorageServiceForMediaFile(mediaFile);
            verify(storageService).deleteFile(TEST_STORAGE_KEY, mediaFile);
            verify(mediaRepository).delete(mediaFile);
        }
    }

    @Nested
    @DisplayName("Media Type Tests")
    class MediaTypeTests {

        @Test
        @DisplayName("Get media type for image with MIME type should return correct MediaType")
        void getMediaType_ImageWithMimeType_ReturnsCorrectMediaType() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .fileType(MediaFile.FileType.IMAGE)
                    .mimeType("image/png")
                    .build();

            // When
            MediaType result = mediaService.getMediaType(mediaFile);

            // Then
            assertEquals(MediaType.IMAGE_PNG, result);
        }

        @Test
        @DisplayName("Get media type for video with MIME type should return correct MediaType")
        void getMediaType_VideoWithMimeType_ReturnsCorrectMediaType() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .fileType(MediaFile.FileType.VIDEO)
                    .mimeType("video/mp4")
                    .build();

            // When
            MediaType result = mediaService.getMediaType(mediaFile);

            // Then
            assertEquals(MediaType.valueOf("video/mp4"), result);
        }

        @Test
        @DisplayName("Get media type for image without MIME type should return default image MediaType")
        void getMediaType_ImageWithoutMimeType_ReturnsDefaultImageMediaType() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .fileType(MediaFile.FileType.IMAGE)
                    .mimeType(null)
                    .build();

            // When
            MediaType result = mediaService.getMediaType(mediaFile);

            // Then
            assertEquals(MediaType.IMAGE_JPEG, result);
        }

        @Test
        @DisplayName("Get media type for video without MIME type should return default video MediaType")
        void getMediaType_VideoWithoutMimeType_ReturnsDefaultVideoMediaType() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .fileType(MediaFile.FileType.VIDEO)
                    .mimeType(null)
                    .build();

            // When
            MediaType result = mediaService.getMediaType(mediaFile);

            // Then
            assertEquals(MediaType.valueOf("video/mp4"), result);
        }

        @Test
        @DisplayName("Get media type for unknown file type should return octet stream")
        void getMediaType_UnknownFileType_ReturnsOctetStream() {
            // Given
            MediaFile mediaFile = MediaFile.builder()
                    .fileType(null)
                    .mimeType(null)
                    .build();

            // When
            MediaType result = mediaService.getMediaType(mediaFile);

            // Then
            assertEquals(MediaType.APPLICATION_OCTET_STREAM, result);
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Upload media with null file should propagate exception")
        void uploadMedia_NullFile_PropagatesException() {
            // When & Then
            assertThrows(
                    NullPointerException.class,
                    () -> mediaService.uploadMedia(TEST_USER_ID, null)
            );
        }

        @Test
        @DisplayName("Get media with invalid UUID format should throw IllegalArgumentException")
        void getMedia_InvalidUuidFormat_ThrowsIllegalArgumentException() {
            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> mediaService.getMedia(TEST_USER_ID, "invalid-uuid")
            );
            
            assertTrue(exception.getMessage().contains("Invalid UUID string"));
        }

        @Test
        @DisplayName("Stream media with invalid UUID format should throw IllegalArgumentException")
        void streamMedia_InvalidUuidFormat_ThrowsIllegalArgumentException() {
            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> mediaService.streamMedia(TEST_USER_ID, "invalid-uuid")
            );
            
            assertTrue(exception.getMessage().contains("Invalid UUID string"));
        }

        @Test
        @DisplayName("Delete media with invalid UUID format should throw IllegalArgumentException")
        void deleteMedia_InvalidUuidFormat_ThrowsIllegalArgumentException() {
            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> mediaService.deleteMedia(TEST_USER_ID, "invalid-uuid")
            );
            
            assertTrue(exception.getMessage().contains("Invalid UUID string"));
        }
    }
}