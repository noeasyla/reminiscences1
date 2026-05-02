package com.memoryjournal.mediaservice.property;

import com.memoryjournal.mediaservice.service.MediaValidator;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.junit.jupiter.api.Tag;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property tests for media compression quality preservation.
 * 
 * Validates: Requirements 3.5
 * Property 5: Media Compression Quality Preservation
 * 
 * For any compressible image file, when compression is applied, the resulting file 
 * shall be smaller than the original while maintaining visual quality above a minimum threshold.
 */
@Tag("property")
@Tag("Feature: memory-journal-system")
@Tag("Property 5: Media Compression Quality Preservation")
public class MediaCompressionQualityPropertyTests {

    // Configuration constants (should match MediaValidator configuration)
    private static final int THUMBNAIL_MAX_DIMENSION = 200;
    private static final List<String> COMPRESSIBLE_IMAGE_FORMATS = Arrays.asList(
        "jpg", "jpeg", "png"  // These formats support compression
    );
    
    /**
     * Property 5.1: Compression Reduces File Size for Large Images
     * 
     * For any compressible image file larger than thumbnail dimensions (200x200),
     * when thumbnail generation (compression) is applied, the resulting file 
     * shall be smaller than the original.
     * 
     * Validates Requirement 3.5: Media compression reduces file size
     */
    @Property(tries = 30)
    void compressionReducesFileSizeForLargeImagesProperty(
            @ForAll("largeCompressibleImages") MultipartFile originalImage) {
        
        // Given: A large compressible image file (larger than thumbnail dimensions)
        
        // When: Generate thumbnail (compression)
        MediaValidator validator = new MediaValidator();
        byte[] compressedBytes;
        try {
            compressedBytes = validator.generateThumbnail(originalImage);
        } catch (Exception e) {
            fail("Thumbnail generation should not fail for valid compressible images: " + e.getMessage());
            return;
        }
        
        // Then: Compressed file should be smaller than original
        long originalSize = originalImage.getSize();
        long compressedSize = compressedBytes.length;
        
        assertTrue(compressedSize < originalSize,
            String.format("Compressed file should be smaller than original. " +
                         "Original: %d bytes, Compressed: %d bytes, " +
                         "Reduction: %.1f%%",
                         originalSize, compressedSize,
                         (1.0 - (double)compressedSize / originalSize) * 100));
    }
    
    /**
     * Property 5.2: Compression Maintains Basic Quality
     * 
     * For any compressible image file, when compression is applied,
     * the resulting image should be readable and have valid dimensions.
     * 
     * Validates Requirement 3.5: Media compression maintains quality
     */
    @Property(tries = 30)
    void compressionMaintainsBasicQualityProperty(
            @ForAll("compressibleImages") MultipartFile originalImage) {
        
        // Given: A compressible image file
        
        // When: Generate thumbnail (compression)
        MediaValidator validator = new MediaValidator();
        byte[] compressedBytes;
        try {
            compressedBytes = validator.generateThumbnail(originalImage);
        } catch (Exception e) {
            fail("Thumbnail generation should not fail for valid compressible images: " + e.getMessage());
            return;
        }
        
        // Then: Compressed image should be readable
        try {
            BufferedImage compressedImage = ImageIO.read(new ByteArrayInputStream(compressedBytes));
            assertNotNull(compressedImage, "Compressed image should be readable");
            assertTrue(compressedImage.getWidth() > 0, "Compressed image should have positive width");
            assertTrue(compressedImage.getHeight() > 0, "Compressed image should have positive height");
        } catch (IOException e) {
            fail("Compressed image should be readable: " + e.getMessage());
        }
    }
    
    // Arbitrary providers for test data generation
    
    @Provide
    Arbitrary<MultipartFile> largeCompressibleImages() {
        return Arbitraries.of("jpg", "png")
            .flatMap(format -> {
                String filename = "large_image." + format;
                String contentType = "image/" + (format.equals("jpg") ? "jpeg" : format);
                
                // Generate dimensions larger than thumbnail size
                return Arbitraries.integers()
                    .between(THUMBNAIL_MAX_DIMENSION + 1, 400)
                    .flatMap(width -> Arbitraries.integers()
                        .between(THUMBNAIL_MAX_DIMENSION + 1, 400)
                        .map(height -> createSimpleImageFile(filename, contentType, width, height, format)));
            });
    }
    
    @Provide
    Arbitrary<MultipartFile> compressibleImages() {
        return Arbitraries.of("jpg", "png")
            .flatMap(format -> {
                String filename = "image." + format;
                String contentType = "image/" + (format.equals("jpg") ? "jpeg" : format);
                
                // Generate various dimensions
                return Arbitraries.integers()
                    .between(50, 300)
                    .flatMap(width -> Arbitraries.integers()
                        .between(50, 300)
                        .map(height -> createSimpleImageFile(filename, contentType, width, height, format)));
            });
    }
    
    private MultipartFile createSimpleImageFile(String filename, String contentType, int width, int height, String format) {
        try {
            // Create a simple test image
            BufferedImage image = new BufferedImage(width, height, 
                format.equals("png") ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
            
            // Draw a simple pattern
            Graphics2D g = image.createGraphics();
            
            // Fill with solid color
            g.setColor(Color.RED);
            g.fillRect(0, 0, width, height);
            
            // Draw a blue circle
            g.setColor(Color.BLUE);
            g.fillOval(width / 4, height / 4, width / 2, height / 2);
            
            // Draw some text
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, Math.min(width, height) / 10));
            String text = width + "x" + height;
            int textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, (width - textWidth) / 2, height / 2);
            
            g.dispose();
            
            // Convert to bytes
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, format, baos);
            byte[] imageBytes = baos.toByteArray();
            
            return new MockMultipartFile(
                "file",
                filename,
                contentType,
                new ByteArrayInputStream(imageBytes)
            ) {
                @Override
                public long getSize() {
                    return imageBytes.length;
                }
                
                @Override
                public byte[] getBytes() throws IOException {
                    return imageBytes;
                }
            };
        } catch (IOException e) {
            throw new RuntimeException("Failed to create test image: " + filename, e);
        }
    }
}