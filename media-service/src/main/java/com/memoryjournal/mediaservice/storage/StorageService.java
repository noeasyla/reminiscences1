package com.memoryjournal.mediaservice.storage;

import com.memoryjournal.mediaservice.model.MediaFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Optional;

/**
 * Storage service abstraction for handling file storage operations.
 * Supports multiple storage providers (local, S3, Azure Blob, Google Cloud Storage).
 * 
 * Validates: Requirements 3.3, 3.4
 */
public interface StorageService {

    /**
     * Stores a file and returns the storage key.
     * 
     * @param file The file to store
     * @param mediaFile The media file metadata
     * @return The storage key for retrieving the file
     * @throws StorageException if storage operation fails
     */
    String storeFile(MultipartFile file, MediaFile mediaFile) throws StorageException;

    /**
     * Retrieves a file as an input stream.
     * 
     * @param storageKey The storage key of the file
     * @param mediaFile The media file metadata
     * @return InputStream for reading the file
     * @throws StorageException if retrieval operation fails
     */
    InputStream retrieveFile(String storageKey, MediaFile mediaFile) throws StorageException;

    /**
     * Deletes a file from storage.
     * 
     * @param storageKey The storage key of the file
     * @param mediaFile The media file metadata
     * @return true if deletion was successful, false otherwise
     * @throws StorageException if deletion operation fails
     */
    boolean deleteFile(String storageKey, MediaFile mediaFile) throws StorageException;

    /**
     * Gets the file size in bytes.
     * 
     * @param storageKey The storage key of the file
     * @param mediaFile The media file metadata
     * @return File size in bytes
     * @throws StorageException if operation fails
     */
    long getFileSize(String storageKey, MediaFile mediaFile) throws StorageException;

    /**
     * Checks if a file exists in storage.
     * 
     * @param storageKey The storage key of the file
     * @param mediaFile The media file metadata
     * @return true if file exists, false otherwise
     * @throws StorageException if operation fails
     */
    boolean fileExists(String storageKey, MediaFile mediaFile) throws StorageException;

    /**
     * Gets the storage provider type.
     * 
     * @return The storage provider type
     */
    MediaFile.StorageProvider getStorageProvider();
}