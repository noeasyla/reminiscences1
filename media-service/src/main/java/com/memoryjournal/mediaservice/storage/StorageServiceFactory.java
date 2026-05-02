package com.memoryjournal.mediaservice.storage;

import com.memoryjournal.mediaservice.model.MediaFile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory for creating storage service instances based on storage provider.
 * 
 * Validates: Requirements 3.3, 3.4
 */
@Component
public class StorageServiceFactory {

    private final Map<MediaFile.StorageProvider, StorageService> storageServices;

    /**
     * Creates a storage service factory with the given storage services.
     *
     * @param storageServices List of storage service implementations
     */
    public StorageServiceFactory(List<StorageService> storageServices) {
        this.storageServices = storageServices.stream()
                .collect(Collectors.toMap(
                        StorageService::getStorageProvider,
                        Function.identity()
                ));
    }

    /**
     * Gets the storage service for the specified storage provider.
     *
     * @param storageProvider The storage provider
     * @return The storage service implementation
     * @throws IllegalArgumentException if no storage service is found for the provider
     */
    public StorageService getStorageService(MediaFile.StorageProvider storageProvider) {
        StorageService service = storageServices.get(storageProvider);
        if (service == null) {
            throw new IllegalArgumentException(
                    "No storage service found for provider: " + storageProvider
            );
        }
        return service;
    }

    /**
     * Gets the default storage service (LOCAL).
     *
     * @return The default storage service
     */
    public StorageService getDefaultStorageService() {
        return getStorageService(MediaFile.StorageProvider.LOCAL);
    }

    /**
     * Gets the storage service for a media file based on its storage provider.
     *
     * @param mediaFile The media file
     * @return The storage service for the media file
     */
    public StorageService getStorageServiceForMediaFile(MediaFile mediaFile) {
        return getStorageService(mediaFile.getStorageProvider());
    }
}