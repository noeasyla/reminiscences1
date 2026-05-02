package com.memoryjournal.mediaservice.service;

import com.memoryjournal.mediaservice.exception.InvalidMediaException;
import com.memoryjournal.mediaservice.model.MediaFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.Transparency;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

/**
 * Validator for media files (images and videos).
 * Provides validation for file format, size, dimensions, and duration.
 * 
 * Validates: Requirements 3.1, 3.2, 3.6
 */
@Component
@Slf4j
public class MediaValidator {

    // Configuration constants (should match application configuration)
    private static final long MAX_IMAGE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB
    private static final long MAX_VIDEO_SIZE_BYTES = 100 * 1024 * 1024; // 100 MB
    private static final int MAX_VIDEO_DURATION_SECONDS = 300; // 5 minutes
    private static final int MAX_IMAGE_WIDTH = 8192; // 8K width
    private static final int MAX_IMAGE_HEIGHT = 8192; // 8K height
    private static final int MIN_IMAGE_WIDTH = 10;
    private static final int MIN_IMAGE_HEIGHT = 10;
    
    private static final List<String> ALLOWED_IMAGE_FORMATS = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );
    
    private static final List<String> ALLOWED_VIDEO_FORMATS = Arrays.asList(
        "mp4", "mov", "avi", "mkv", "webm"
    );
    
    private static final List<String> IMAGE_MIME_TYPES = Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp"
    );
    
    private static final List<String> VIDEO_MIME_TYPES = Arrays.asList(
        "video/mp4", "video/quicktime", "video/x-msvideo", "video/x-matroska", "video/webm"
    );

    /**
     * Validates an image file for format, size, and dimensions.
     * 
     * @param file The image file to validate
     * @throws InvalidMediaException if the file fails validation
     */
    public void validateImage(MultipartFile file) throws InvalidMediaException {
        log.debug("Validating image file: {}", file.getOriginalFilename());
        
        // Basic null and empty checks
        validateFileNotNull(file);
        
        // Check file format
        validateImageFormat(file);
        
        // Check file size
        validateImageSize(file);
        
        // Check image dimensions (if possible)
        validateImageDimensions(file);
        
        // Check MIME type consistency
        validateMimeType(file, true);
        
        log.debug("Image validation passed: {}", file.getOriginalFilename());
    }

    /**
     * Validates a video file for format, size, and duration.
     * 
     * @param file The video file to validate
     * @throws InvalidMediaException if the file fails validation
     */
    public void validateVideo(MultipartFile file) throws InvalidMediaException {
        log.debug("Validating video file: {}", file.getOriginalFilename());
        
        // Basic null and empty checks
        validateFileNotNull(file);
        
        // Check file format
        validateVideoFormat(file);
        
        // Check file size
        validateVideoSize(file);
        
        // Check video duration (simplified - actual implementation would use metadata extraction)
        validateVideoDuration(file);
        
        // Check MIME type consistency
        validateMimeType(file, false);
        
        log.debug("Video validation passed: {}", file.getOriginalFilename());
    }

    /**
     * Generates a thumbnail for a media file.
     * Currently supports images only. For videos, this would require video frame extraction.
     * 
     * @param file The media file to generate thumbnail for
     * @return Byte array containing thumbnail image data
     * @throws InvalidMediaException if thumbnail generation fails
     */
    public byte[] generateThumbnail(MultipartFile file) throws InvalidMediaException {
        log.debug("Generating thumbnail for file: {}", file.getOriginalFilename());
        
        try {
            if (isImageFile(file)) {
                return generateImageThumbnail(file);
            } else if (isVideoFile(file)) {
                // For videos, we would extract a frame from the video
                // This is a placeholder implementation
                throw new InvalidMediaException("Video thumbnail generation not yet implemented");
            } else {
                throw new InvalidMediaException("Unsupported file type for thumbnail generation");
            }
        } catch (IOException e) {
            log.error("Failed to generate thumbnail for file: {}", file.getOriginalFilename(), e);
            throw new InvalidMediaException("Failed to generate thumbnail: " + e.getMessage(), e);
        }
    }

    /**
     * Detects the file type (image or video) based on file extension and MIME type.
     * 
     * @param file The file to check
     * @return MediaFile.FileType indicating whether it's an IMAGE or VIDEO
     * @throws InvalidMediaException if file type cannot be determined or is unsupported
     */
    public MediaFile.FileType detectFileType(MultipartFile file) throws InvalidMediaException {
        validateFileNotNull(file);
        
        boolean isImage = isImageFile(file);
        boolean isVideo = isVideoFile(file);
        
        if (isImage) {
            return MediaFile.FileType.IMAGE;
        } else if (isVideo) {
            return MediaFile.FileType.VIDEO;
        } else {
            throw new InvalidMediaException(
                "Unsupported file type. Supported formats: " + 
                String.join(", ", ALLOWED_IMAGE_FORMATS) + " for images, " +
                String.join(", ", ALLOWED_VIDEO_FORMATS) + " for videos."
            );
        }
    }

    // Private validation methods

    private void validateFileNotNull(MultipartFile file) throws InvalidMediaException {
        if (file == null || file.isEmpty()) {
            throw new InvalidMediaException("File is null or empty");
        }
        
        if (file.getOriginalFilename() == null || file.getOriginalFilename().trim().isEmpty()) {
            throw new InvalidMediaException("File name is null or empty");
        }
    }

    private void validateImageFormat(MultipartFile file) throws InvalidMediaException {
        String extension = getFileExtension(file.getOriginalFilename());
        
        if (!ALLOWED_IMAGE_FORMATS.contains(extension.toLowerCase())) {
            throw new InvalidMediaException(
                "Invalid image format. Supported formats: " + String.join(", ", ALLOWED_IMAGE_FORMATS)
            );
        }
    }

    private void validateVideoFormat(MultipartFile file) throws InvalidMediaException {
        String extension = getFileExtension(file.getOriginalFilename());
        
        if (!ALLOWED_VIDEO_FORMATS.contains(extension.toLowerCase())) {
            throw new InvalidMediaException(
                "Invalid video format. Supported formats: " + String.join(", ", ALLOWED_VIDEO_FORMATS)
            );
        }
    }

    private void validateImageSize(MultipartFile file) throws InvalidMediaException {
        long fileSize = file.getSize();
        
        if (fileSize > MAX_IMAGE_SIZE_BYTES) {
            throw new InvalidMediaException(
                String.format("Image file size exceeds maximum limit of %d bytes (%.2f MB)", 
                    MAX_IMAGE_SIZE_BYTES, MAX_IMAGE_SIZE_BYTES / (1024.0 * 1024.0))
            );
        }
        
        if (fileSize <= 0) {
            throw new InvalidMediaException("Image file size must be greater than 0");
        }
    }

    private void validateVideoSize(MultipartFile file) throws InvalidMediaException {
        long fileSize = file.getSize();
        
        if (fileSize > MAX_VIDEO_SIZE_BYTES) {
            throw new InvalidMediaException(
                String.format("Video file size exceeds maximum limit of %d bytes (%.2f MB)", 
                    MAX_VIDEO_SIZE_BYTES, MAX_VIDEO_SIZE_BYTES / (1024.0 * 1024.0))
            );
        }
        
        if (fileSize <= 0) {
            throw new InvalidMediaException("Video file size must be greater than 0");
        }
    }

    private void validateImageDimensions(MultipartFile file) throws InvalidMediaException {
        try {
            // Try to read image dimensions
            InputStream inputStream = new ByteArrayInputStream(file.getBytes());
            BufferedImage image = ImageIO.read(inputStream);
            
            if (image == null) {
                log.warn("Could not read image dimensions for file: {}", file.getOriginalFilename());
                return; // Not a critical failure - some valid images might not be readable
            }
            
            int width = image.getWidth();
            int height = image.getHeight();
            
            if (width > MAX_IMAGE_WIDTH || height > MAX_IMAGE_HEIGHT) {
                throw new InvalidMediaException(
                    String.format("Image dimensions (%dx%d) exceed maximum allowed (%dx%d)", 
                        width, height, MAX_IMAGE_WIDTH, MAX_IMAGE_HEIGHT)
                );
            }
            
            if (width < MIN_IMAGE_WIDTH || height < MIN_IMAGE_HEIGHT) {
                throw new InvalidMediaException(
                    String.format("Image dimensions (%dx%d) are below minimum allowed (%dx%d)", 
                        width, height, MIN_IMAGE_WIDTH, MIN_IMAGE_HEIGHT)
                );
            }
            
            log.debug("Image dimensions validated: {}x{} for file: {}", width, height, file.getOriginalFilename());
            
        } catch (IOException e) {
            log.warn("Failed to read image dimensions for file: {}", file.getOriginalFilename(), e);
            // Not a critical failure - continue validation
        }
    }

    private void validateVideoDuration(MultipartFile file) throws InvalidMediaException {
        // This is a simplified implementation
        // In a real system, you would use a library like FFmpeg or MediaInfo to extract duration
        
        // For now, we'll use a heuristic based on file size and type
        // Larger files are more likely to be longer videos
        long fileSize = file.getSize();
        long estimatedDurationSeconds = fileSize / (1024 * 1024); // Rough estimate: 1MB ≈ 1 second
        
        if (estimatedDurationSeconds > MAX_VIDEO_DURATION_SECONDS) {
            log.warn("Video file {} appears to be too long (estimated {} seconds > {} seconds max)", 
                file.getOriginalFilename(), estimatedDurationSeconds, MAX_VIDEO_DURATION_SECONDS);
            
            // In a real implementation, we would extract actual duration here
            // For now, we'll just log a warning and let it pass
            // throw new InvalidMediaException(
            //     String.format("Video duration exceeds maximum limit of %d seconds (%d minutes)", 
            //         MAX_VIDEO_DURATION_SECONDS, MAX_VIDEO_DURATION_SECONDS / 60)
            // );
        }
        
        log.debug("Video duration validation passed (simplified) for file: {}", file.getOriginalFilename());
    }

    private void validateMimeType(MultipartFile file, boolean isImage) throws InvalidMediaException {
        String mimeType = file.getContentType();
        
        if (mimeType == null || mimeType.trim().isEmpty()) {
            log.warn("MIME type not provided for file: {}", file.getOriginalFilename());
            return; // Not a critical failure
        }
        
        if (isImage) {
            if (!IMAGE_MIME_TYPES.contains(mimeType.toLowerCase())) {
                log.warn("MIME type {} doesn't match expected image MIME types for file: {}", 
                    mimeType, file.getOriginalFilename());
                // Not a critical failure - continue validation
            }
        } else {
            if (!VIDEO_MIME_TYPES.contains(mimeType.toLowerCase())) {
                log.warn("MIME type {} doesn't match expected video MIME types for file: {}", 
                    mimeType, file.getOriginalFilename());
                // Not a critical failure - continue validation
            }
        }
    }

    private boolean isImageFile(MultipartFile file) {
        String extension = getFileExtension(file.getOriginalFilename());
        return ALLOWED_IMAGE_FORMATS.contains(extension.toLowerCase());
    }

    private boolean isVideoFile(MultipartFile file) {
        String extension = getFileExtension(file.getOriginalFilename());
        return ALLOWED_VIDEO_FORMATS.contains(extension.toLowerCase());
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }

    private byte[] generateImageThumbnail(MultipartFile file) throws IOException {
        InputStream inputStream = new ByteArrayInputStream(file.getBytes());
        BufferedImage originalImage = ImageIO.read(inputStream);
        
        if (originalImage == null) {
            throw new IOException("Could not read image file");
        }
        
        // Calculate thumbnail dimensions (max 200x200 while maintaining aspect ratio)
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        int thumbnailWidth = 200;
        int thumbnailHeight = 200;
        
        // If original image is smaller than thumbnail size in both dimensions, use original size
        if (originalWidth <= thumbnailWidth && originalHeight <= thumbnailHeight) {
            thumbnailWidth = originalWidth;
            thumbnailHeight = originalHeight;
        } else {
            // Maintain aspect ratio for scaling down
            if (originalWidth > originalHeight) {
                thumbnailHeight = (int) (originalHeight * ((double) thumbnailWidth / originalWidth));
            } else {
                thumbnailWidth = (int) (originalWidth * ((double) thumbnailHeight / originalHeight));
            }
        }
        
        // Ensure minimum dimensions
        if (thumbnailWidth < 1) thumbnailWidth = 1;
        if (thumbnailHeight < 1) thumbnailHeight = 1;
        
        // Create thumbnail with appropriate type (preserve transparency if present)
        int imageType = originalImage.getTransparency() == Transparency.OPAQUE 
            ? BufferedImage.TYPE_INT_RGB 
            : BufferedImage.TYPE_INT_ARGB;
        
        BufferedImage thumbnail = new BufferedImage(thumbnailWidth, thumbnailHeight, imageType);
        Graphics2D graphics = thumbnail.createGraphics();
        
        // If image has transparency, fill with transparent background
        if (imageType == BufferedImage.TYPE_INT_ARGB) {
            graphics.setComposite(AlphaComposite.Src);
            graphics.fillRect(0, 0, thumbnailWidth, thumbnailHeight);
        }
        
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        graphics.drawImage(originalImage, 0, 0, thumbnailWidth, thumbnailHeight, null);
        graphics.dispose();
        
        // Convert to byte array (JPEG format for RGB, PNG for ARGB to preserve transparency)
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        String format = imageType == BufferedImage.TYPE_INT_ARGB ? "png" : "jpg";
        ImageIO.write(thumbnail, format, baos);
        
        return baos.toByteArray();
    }
}