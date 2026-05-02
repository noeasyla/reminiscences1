package com.memoryjournal.mediaservice.service;

import com.memoryjournal.mediaservice.exception.InvalidMediaException;
import com.memoryjournal.mediaservice.model.MediaFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration-style tests for MediaValidator that test multiple validation
 * scenarios together.
 */
class MediaValidatorIntegrationTest {

    private MediaValidator mediaValidator;

    @BeforeEach
    void setUp() {
        mediaValidator = new MediaValidator();
    }

    @Test
    @DisplayName("Complete validation flow for valid image should succeed")
    void completeValidation_ValidImage_Success() {
        // Given
        MultipartFile imageFile = createMockFile("test.jpg", "image/jpeg", 1024 * 1024); // 1MB

        // When & Then - All validations should pass
        assertDoesNotThrow(() -> mediaValidator.validateImage(imageFile));
        
        MediaFile.FileType fileType = mediaValidator.detectFileType(imageFile);
        assertEquals(MediaFile.FileType.IMAGE, fileType);
        
        assertDoesNotThrow(() -> {
            byte[] thumbnail = mediaValidator.generateThumbnail(imageFile);
            assertNotNull(thumbnail);
            assertTrue(thumbnail.length > 0);
        });
    }

    @Test
    @DisplayName("Complete validation flow for valid video should succeed")
    void completeValidation_ValidVideo_Success() {
        // Given
        MultipartFile videoFile = createMockFile("test.mp4", "video/mp4", 10 * 1024 * 1024); // 10MB

        // When & Then - All validations should pass
        assertDoesNotThrow(() -> mediaValidator.validateVideo(videoFile));
        
        MediaFile.FileType fileType = mediaValidator.detectFileType(videoFile);
        assertEquals(MediaFile.FileType.VIDEO, fileType);
        
        // Video thumbnail generation not implemented yet
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.generateThumbnail(videoFile));
        assertTrue(exception.getMessage().contains("not yet implemented"));
    }

    @Test
    @DisplayName("Image validation should fail for file pretending to be image but with video extension")
    void validateImage_VideoExtension_ThrowsException() {
        // Given - File with video extension but image MIME type
        MultipartFile fakeImage = createMockFile("fake.mp4", "image/jpeg", 1024);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(fakeImage));
        assertTrue(exception.getMessage().contains("format"));
    }

    @Test
    @DisplayName("Video validation should fail for file pretending to be video but with image extension")
    void validateVideo_ImageExtension_ThrowsException() {
        // Given - File with image extension but video MIME type
        MultipartFile fakeVideo = createMockFile("fake.jpg", "video/mp4", 1024 * 1024);

        // When & Then
        InvalidMediaException exception = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateVideo(fakeVideo));
        assertTrue(exception.getMessage().contains("format"));
    }

    @Test
    @DisplayName("File type detection should work for all supported formats")
    void detectFileType_AllSupportedFormats_Success() {
        // Test all image formats
        String[] imageFormats = {"test.jpg", "image.jpeg", "photo.png", "graphic.gif", "drawing.bmp", "image.webp"};
        for (String filename : imageFormats) {
            MultipartFile file = createMockFile(filename, "image/" + getExtension(filename), 1024);
            assertEquals(MediaFile.FileType.IMAGE, mediaValidator.detectFileType(file),
                "Should detect as IMAGE: " + filename);
        }

        // Test all video formats
        String[] videoFormats = {"video.mp4", "movie.mov", "clip.avi", "film.mkv", "animation.webm"};
        for (String filename : videoFormats) {
            MultipartFile file = createMockFile(filename, "video/" + getExtension(filename), 1024 * 1024);
            assertEquals(MediaFile.FileType.VIDEO, mediaValidator.detectFileType(file),
                "Should detect as VIDEO: " + filename);
        }
    }

    @Test
    @DisplayName("Validation should handle boundary cases correctly")
    void validation_BoundaryCases_CorrectBehavior() {
        // Test exact maximum size for image
        MultipartFile maxSizeImage = createMockFile("max.jpg", "image/jpeg", 10 * 1024 * 1024); // Exactly 10MB
        assertDoesNotThrow(() -> mediaValidator.validateImage(maxSizeImage),
            "Image at exact maximum size should pass");

        // Test exact maximum size for video
        MultipartFile maxSizeVideo = createMockFile("max.mp4", "video/mp4", 100 * 1024 * 1024); // Exactly 100MB
        assertDoesNotThrow(() -> mediaValidator.validateVideo(maxSizeVideo),
            "Video at exact maximum size should pass");

        // Test one byte over maximum for image
        MultipartFile oversizeImage = createMockFile("oversize.jpg", "image/jpeg", 10 * 1024 * 1024 + 1); // 10MB + 1 byte
        InvalidMediaException imageException = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(oversizeImage));
        assertTrue(imageException.getMessage().contains("size"));

        // Test one byte over maximum for video
        MultipartFile oversizeVideo = createMockFile("oversize.mp4", "video/mp4", 100 * 1024 * 1024 + 1); // 100MB + 1 byte
        InvalidMediaException videoException = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateVideo(oversizeVideo));
        assertTrue(videoException.getMessage().contains("size"));
    }

    @Test
    @DisplayName("Validation should provide descriptive error messages")
    void validation_ErrorMessages_Descriptive() {
        // Test format error
        MultipartFile invalidFormat = createMockFile("test.pdf", "application/pdf", 1024);
        InvalidMediaException formatException = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(invalidFormat));
        assertTrue(formatException.getMessage().contains("format"));
        assertTrue(formatException.getMessage().contains("Supported"));

        // Test size error
        MultipartFile oversized = createMockFile("big.jpg", "image/jpeg", 20 * 1024 * 1024); // 20MB > 10MB limit
        InvalidMediaException sizeException = assertThrows(InvalidMediaException.class,
            () -> mediaValidator.validateImage(oversized));
        assertTrue(sizeException.getMessage().contains("size"));
        assertTrue(sizeException.getMessage().contains("10")); // Should mention 10MB limit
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
            public byte[] getBytes() {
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
}