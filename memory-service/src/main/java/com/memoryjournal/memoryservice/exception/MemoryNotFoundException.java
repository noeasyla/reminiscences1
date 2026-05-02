package com.memoryjournal.memoryservice.exception;

import com.memoryjournal.common.exception.ResourceNotFoundException;

import java.util.UUID;

public class MemoryNotFoundException extends ResourceNotFoundException {
    
    public MemoryNotFoundException(UUID memoryId) {
        super("Memory not found with id: " + memoryId);
    }
    
    public MemoryNotFoundException(UUID memoryId, UUID userId) {
        super("Memory not found with id: " + memoryId + " for user: " + userId);
    }
    
    public MemoryNotFoundException(String message) {
        super(message);
    }
}