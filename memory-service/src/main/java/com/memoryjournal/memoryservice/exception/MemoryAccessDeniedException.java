package com.memoryjournal.memoryservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class MemoryAccessDeniedException extends RuntimeException {
    
    public MemoryAccessDeniedException(UUID memoryId, UUID userId) {
        super("User " + userId + " is not authorized to access memory " + memoryId);
    }
    
    public MemoryAccessDeniedException(String message) {
        super(message);
    }
}