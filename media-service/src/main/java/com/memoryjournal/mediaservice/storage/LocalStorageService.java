package com.memoryjournal.mediaservice.storage;

import com.memoryjournal.mediaservice.model.MediaFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Local file system storage implementation.
 * Stores files on the local filesystem.
 * 
 * Validates: Requirements 3.3, 3.4
 */
@Service
@Slf4j
public class LocalStorageService implements StorageService {

    @Value("${storage.local.base-path:./uploads}")
    private String basePath;

    @Value("${storage.local.url-prefix:local://}")
    private String urlPrefix;

    @Override
    public String storeFile(MultipartFile file, MediaFile mediaFile) throws StorageException {
        try {
            // Create unique filename to avoid collisions
            String originalFilename = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID() + (fileExtension.isEmpty() ? "" : "." + fileExtension);
            
            // Create user-specific directory
            Path userDir = Paths.get(basePath, mediaFile.getUserId().toString());
            Files.createDirectories(userDir);
            
            // Store the file
            Path filePath = userDir.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Generate storage key
            String storageKey = urlPrefix + mediaFile.getUserId() + "/" + uniqueFilename;
            
            log.debug("File stored locally: {} -> {}", originalFilename, filePath);
            return storageKey;
            
        } catch (IOException e) {
            log.error("Failed to store file locally: {}", file.getOriginalFilename(), e);
            throw new StorageException("Failed to store file: " + e.getMessage(), e);
        }
    }

    @Override
    public InputStream retrieveFile(String storageKey, MediaFile mediaFile) throws StorageException {
        try {
            Path filePath = getFilePathFromStorageKey(storageKey);
            if (!Files.exists(filePath)) {
                throw new StorageException("File not found: " + storageKey);
            }
            
            return Files.newInputStream(filePath);
            
        } catch (IOException e) {
            log.error("Failed to retrieve file: {}", storageKey, e);
            throw new StorageException("Failed to retrieve file: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteFile(String storageKey, MediaFile mediaFile) throws StorageException {
        try {
            Path filePath = getFilePathFromStorageKey(storageKey);
            if (!Files.exists(filePath)) {
                log.warn("File not found for deletion: {}", storageKey);
                return false;
            }
            
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                log.debug("File deleted: {}", storageKey);
            } else {
                log.warn("File could not be deleted: {}", storageKey);
            }
            
            return deleted;
            
        } catch (IOException e) {
            log.error("Failed to delete file: {}", storageKey, e);
            throw new StorageException("Failed to delete file: " + e.getMessage(), e);
        }
    }

    @Override
    public long getFileSize(String storageKey, MediaFile mediaFile) throws StorageException {
        try {
            Path filePath = getFilePathFromStorageKey(storageKey);
            if (!Files.exists(filePath)) {
                throw new StorageException("File not found: " + storageKey);
            }
            
            return Files.size(filePath);
            
        } catch (IOException e) {
            log.error("Failed to get file size: {}", storageKey, e);
            throw new StorageException("Failed to get file size: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean fileExists(String storageKey, MediaFile mediaFile) throws StorageException {
        try {
            Path filePath = getFilePathFromStorageKey(storageKey);
            return Files.exists(filePath);
            
        } catch (Exception e) {
            log.error("Failed to check file existence: {}", storageKey, e);
            throw new StorageException("Failed to check file existence: " + e.getMessage(), e);
        }
    }

    @Override
    public MediaFile.StorageProvider getStorageProvider() {
        return MediaFile.StorageProvider.LOCAL;
    }

    /**
     * Extracts file extension from filename.
     */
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

    /**
     * Converts storage key to file path.
     */
    private Path getFilePathFromStorageKey(String storageKey) {
        // Remove URL prefix
        String relativePath = storageKey.replace(urlPrefix, "");
        return Paths.get(basePath, relativePath);
    }
}