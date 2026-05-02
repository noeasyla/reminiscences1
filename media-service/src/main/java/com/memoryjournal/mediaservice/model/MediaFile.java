package com.memoryjournal.mediaservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "media_files")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "memory_id")
    private UUID memoryId;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private FileType fileType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "storage_provider", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private StorageProvider storageProvider;

    @Column(name = "storage_key", nullable = false, length = 500)
    private String storageKey;

    @CreationTimestamp
    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    public enum FileType {
        IMAGE,
        VIDEO
    }

    public enum StorageProvider {
        LOCAL,
        S3,
        AZURE_BLOB,
        GOOGLE_CLOUD_STORAGE
    }

    /**
     * Marks the media file as deleted (soft delete).
     * This method updates the isDeleted flag to true.
     */
    public void markAsDeleted() {
        this.isDeleted = true;
    }

    /**
     * Checks if the media file is an image based on file type.
     *
     * @return true if the file type is IMAGE, false otherwise
     */
    public boolean isImage() {
        return FileType.IMAGE.equals(this.fileType);
    }

    /**
     * Checks if the media file is a video based on file type.
     *
     * @return true if the file type is VIDEO, false otherwise
     */
    public boolean isVideo() {
        return FileType.VIDEO.equals(this.fileType);
    }

    /**
     * Checks if the media file is stored locally.
     *
     * @return true if the storage provider is LOCAL, false otherwise
     */
    public boolean isStoredLocally() {
        return StorageProvider.LOCAL.equals(this.storageProvider);
    }

    /**
     * Checks if the media file is stored in cloud storage.
     *
     * @return true if the storage provider is not LOCAL, false otherwise
     */
    public boolean isStoredInCloud() {
        return !StorageProvider.LOCAL.equals(this.storageProvider);
    }

    /**
     * Gets the file extension from the file name.
     *
     * @return the file extension (e.g., "jpg", "mp4") or empty string if no extension found
     */
    public String getFileExtension() {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }

    /**
     * Gets the file name without extension.
     *
     * @return the file name without extension
     */
    public String getFileNameWithoutExtension() {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(0, lastDotIndex);
        }
        return fileName;
    }
}