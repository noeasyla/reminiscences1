package com.memoryjournal.mediaservice.service;

import com.memoryjournal.mediaservice.exception.InvalidMediaException;
import com.memoryjournal.mediaservice.model.MediaFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MediaValidator.
 * Tests image and video validation, file type detection, and thumbnail generation.
 */
@ExtendWith(MockitoExtension.class)
class MediaValidatorTest {

    private MediaValidator mediaValidator;

    // Test constants
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final long MAX_VIDEO_SIZE = 100 * 1024 * 1024; // 100 MB

    @BeforeEach
    void setUp() {
        mediaValidator = new MediaValidator();
    }

    @Test
    @DisplayName("Validate valid image file should succeed")
    void validateImage_ValidImage_Success() {
        // Given
        MultipartFile validImage = createMockFile("test.jpg", "image/jpeg", 1024);

        // When & Then
        assertDoesNotThrow(() -> mediaValidator.validateImage(validImage));
    }

    @Test
    @DisplayName("Validate null image file should throw InvalidMediaException")
    void validateImage_NullFile_ThrowsException() {
        // Given
        MultipartFile nullFile = null;

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(nullFile));
        assertTrue(exception.getMessage().contains("null"));
    }

    @Test
    @DisplayName("Validate empty image file should throw InvalidMediaException")
    void validateImage_EmptyFile_ThrowsException() {
        // Given
        MultipartFile emptyFile = new MockMultipartFile("file", new byte[0]);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(emptyFile));
        assertTrue(exception.getMessage().contains("empty"));
    }

    @Test
    @DisplayName("Validate image with invalid format should throw InvalidMediaException")
    void validateImage_InvalidFormat_ThrowsException() {
        // Given
        MultipartFile invalidFormatFile = createMockFile("test.pdf", "application/pdf", 1024);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(invalidFormatFile));
        assertTrue(exception.getMessage().contains("format"));
    }

    @Test
    @DisplayName("Validate oversized image should throw InvalidMediaException")
    void validateImage_Oversized_ThrowsException() {
        // Given
        MultipartFile oversizedImage = createMockFile("test.jpg", "image/jpeg", MAX_IMAGE_SIZE + 1);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(oversizedImage));
        assertTrue(exception.getMessage().contains("size"));
    }

    @Test
    @DisplayName("Validate valid video file should succeed")
    void validateVideo_ValidVideo_Success() {
        // Given
        MultipartFile validVideo = createMockFile("test.mp4", "video/mp4", 1024 * 1024);

        // When & Then
        assertDoesNotThrow(() -> mediaValidator.validateVideo(validVideo));
    }

    @Test
    @DisplayName("Validate video with invalid format should throw InvalidMediaException")
    void validateVideo_InvalidFormat_ThrowsException() {
        // Given
        MultipartFile invalidFormatFile = createMockFile("test.mp3", "audio/mpeg", 1024 * 1024);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateVideo(invalidFormatFile));
        assertTrue(exception.getMessage().contains("format"));
    }

    @Test
    @DisplayName("Validate oversized video should throw InvalidMediaException")
    void validateVideo_Oversized_ThrowsException() {
        // Given
        MultipartFile oversizedVideo = createMockFile("test.mp4", "video/mp4", MAX_VIDEO_SIZE + 1);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateVideo(oversizedVideo));
        assertTrue(exception.getMessage().contains("size"));
    }

    @Test
    @DisplayName("Detect file type for image should return IMAGE")
    void detectFileType_ImageFile_ReturnsImage() {
        // Given
        MultipartFile imageFile = createMockFile("test.png", "image/png", 1024);

        // When
        MediaFile.FileType fileType = mediaValidator.detectFileType(imageFile);

        // Then
        assertEquals(MediaFile.FileType.IMAGE, fileType);
    }

    @Test
    @DisplayName("Detect file type for video should return VIDEO")
    void detectFileType_VideoFile_ReturnsVideo() {
        // Given
        MultipartFile videoFile = createMockFile("test.mp4", "video/mp4", 1024 * 1024);

        // When
        MediaFile.FileType fileType = mediaValidator.detectFileType(videoFile);

        // Then
        assertEquals(MediaFile.FileType.VIDEO, fileType);
    }

    @Test
    @DisplayName("Detect file type for unsupported file should throw InvalidMediaException")
    void detectFileType_UnsupportedFile_ThrowsException() {
        // Given
        MultipartFile unsupportedFile = createMockFile("test.pdf", "application/pdf", 1024);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.detectFileType(unsupportedFile));
        assertTrue(exception.getMessage().contains("Unsupported"));
    }

    @Test
    @DisplayName("Generate thumbnail for image should succeed")
    void generateThumbnail_ImageFile_ReturnsThumbnail() {
        // Given
        // Create a simple 100x100 red image
        int width = 100;
        int height = 100;
        byte[] imageData = createSimpleImageData(width, height);
        MultipartFile imageFile = new MockMultipartFile(
            "test.jpg",
            "test.jpg",
            "image/jpeg",
            new ByteArrayInputStream(imageData)
        );

        // When
        byte[] thumbnail = mediaValidator.generateThumbnail(imageFile);

        // Then
        assertNotNull(thumbnail);
        assertTrue(thumbnail.length > 0);
    }

    @Test
    @DisplayName("Generate thumbnail for video should throw InvalidMediaException")
    void generateThumbnail_VideoFile_ThrowsException() {
        // Given
        MultipartFile videoFile = createMockFile("test.mp4", "video/mp4", 1024 * 1024);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.generateThumbnail(videoFile));
        assertTrue(exception.getMessage().contains("not yet implemented"));
    }

    @Test
    @DisplayName("Validate multiple image formats should all succeed")
    void validateImage_MultipleFormats_Success() {
        // Given
        String[] imageFormats = {"test.jpg", "image.jpeg", "photo.png", "graphic.gif", "drawing.bmp", "image.webp"};

        for (String filename : imageFormats) {
            MultipartFile imageFile = createMockFile(filename, "image/" + getExtension(filename), 1024);

            // When & Then
            assertDoesNotThrow(() -> mediaValidator.validateImage(imageFile),
                "Image validation should pass for format: " + filename);
        }
    }

    @Test
    @DisplayName("Validate multiple video formats should all succeed")
    void validateVideo_MultipleFormats_Success() {
        // Given
        String[] videoFormats = {"video.mp4", "movie.mov", "clip.avi", "film.mkv", "animation.webm"};

        for (String filename : videoFormats) {
            MultipartFile videoFile = createMockFile(filename, "video/" + getExtension(filename), 1024 * 1024);

            // When & Then
            assertDoesNotThrow(() -> mediaValidator.validateVideo(videoFile),
                "Video validation should pass for format: " + filename);
        }
    }

    @Test
    @DisplayName("Validate image with zero size should throw InvalidMediaException")
    void validateImage_ZeroSize_ThrowsException() {
        // Given
        MultipartFile zeroSizeImage = createMockFile("test.jpg", "image/jpeg", 0);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(zeroSizeImage));
        assertTrue(exception.getMessage().contains("greater than 0"));
    }

    @Test
    @DisplayName("Validate video with zero size should throw InvalidMediaException")
    void validateVideo_ZeroSize_ThrowsException() {
        // Given
        MultipartFile zeroSizeVideo = createMockFile("test.mp4", "video/mp4", 0);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateVideo(zeroSizeVideo));
        assertTrue(exception.getMessage().contains("greater than 0"));
    }

    @Test
    @DisplayName("Validate image with null filename should throw InvalidMediaException")
    void validateImage_NullFilename_ThrowsException() {
        // Given
        MultipartFile nullFilenameFile = new MockMultipartFile(
            "file",
            null,
            "image/jpeg",
            new byte[]{1, 2, 3}
        );

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(nullFilenameFile));
        assertTrue(exception.getMessage().contains("name"));
    }

    // Helper methods

    private MultipartFile createMockFile(String filename, String contentType, long size) {
        byte[] content = new byte[(int) Math.min(size, 100)]; // Limit content size for performance
        for (int i = 0; i < content.length; i++) {
            content[i] = (byte) (i % 256);
        }
        
        return new MockMultipartFile(
            "file",
            filename,
            contentType,
            new ByteArrayInputStream(content)
        ) {
            @Override
            public long getSize() {
                return size;
            }
            
            @Override
            public byte[] getBytes() throws IOException {
                return content;
            }
        };
    }

    private String getExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }

    private byte[] createSimpleImageData(int width, int height) {
        // Create a simple RGB image data (simplified - actual image creation would be more complex)
        // This is just a placeholder for testing
        int bytesPerPixel = 3; // RGB
        byte[] imageData = new byte[width * height * bytesPerPixel];
        
        // Fill with simple pattern
        for (int i = 0; i < imageData.length; i++) {
            imageData[i] = (byte) (i % 256);
        }
        
        return imageData;
    }
}