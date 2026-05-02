package com.memoryjournal.memoryservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "memory_id", nullable = false)
    private Memory memory;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_type", nullable = false, length = 20)
    private String fileType; // "IMAGE", "VIDEO"

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "storage_provider", nullable = false, length = 50)
    private String storageProvider; // "LOCAL", "S3", etc.

    @Column(name = "storage_key", nullable = false, length = 500)
    private String storageKey;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    /**
     * Creates a new media file with the given user ID and memory.
     *
     * @param userId the user ID
     * @param memory the memory this media file belongs to
     * @param fileName the file name
     * @param filePath the file path
     * @param fileType the file type ("IMAGE" or "VIDEO")
     * @param fileSize the file size in bytes
     * @param mimeType the MIME type
     * @param storageProvider the storage provider ("LOCAL", "S3", etc.)
     * @param storageKey the storage key
     * @return a new MediaFile instance
     */
    public static MediaFile create(
            UUID userId,
            Memory memory,
            String fileName,
            String filePath,
            String fileType,
            Long fileSize,
            String mimeType,
            String storageProvider,
            String storageKey) {
        
        return MediaFile.builder()
                .userId(userId)
                .memory(memory)
                .fileName(fileName)
                .filePath(filePath)
                .fileType(fileType)
                .fileSize(fileSize)
                .mimeType(mimeType)
                .storageProvider(storageProvider)
                .storageKey(storageKey)
                .uploadedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Checks if this media file belongs to the specified user.
     *
     * @param userId the user ID to check
     * @return true if this media file belongs to the user, false otherwise
     */
    public boolean belongsToUser(UUID userId) {
        return this.userId.equals(userId);
    }

    /**
     * Soft delete this media file.
     */
    public void softDelete() {
        this.isDeleted = true;
    }

    /**
     * Restore this media file from soft delete.
     */
    public void restore() {
        this.isDeleted = false;
    }
}