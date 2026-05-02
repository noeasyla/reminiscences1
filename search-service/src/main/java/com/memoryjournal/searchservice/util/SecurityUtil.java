package com.memoryjournal.searchservice.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

/**
 * Utility class for security-related operations.
 * Extracts user ID from request headers (set by API Gateway after JWT validation).
 */
@Component
@Slf4j
public class SecurityUtil {

    private static final String USER_ID_HEADER = "X-User-Id";

    /**
     * Get the current authenticated user ID from request header.
     * The API Gateway should validate JWT and set this header.
     *
     * @return the user ID as UUID
     * @throws IllegalStateException if no user ID header is found or user ID is invalid
     */
    public UUID getCurrentUserId() {
        String userIdString = getCurrentUserIdAsString();
        
        try {
            return UUID.fromString(userIdString);
        } catch (IllegalArgumentException e) {
            log.error("Invalid UUID format for user ID: {}", userIdString);
            throw new IllegalStateException("Invalid user ID format");
        }
    }

    /**
     * Get the current authenticated user ID as string from request header.
     *
     * @return the user ID as string
     * @throws IllegalStateException if no user ID header is found
     */
    public String getCurrentUserIdAsString() {
        HttpServletRequest request = getCurrentRequest();
        
        if (request == null) {
            log.error("No HTTP request available");
            throw new IllegalStateException("No HTTP request available");
        }
        
        String userId = request.getHeader(USER_ID_HEADER);
        
        if (userId == null || userId.trim().isEmpty()) {
            log.error("No user ID found in header: {}", USER_ID_HEADER);
            throw new IllegalStateException("No authenticated user found");
        }
        
        return userId.trim();
    }

    /**
     * Check if the current request has a user ID header.
     *
     * @return true if user ID header is present, false otherwise
     */
    public boolean isAuthenticated() {
        try {
            HttpServletRequest request = getCurrentRequest();
            if (request == null) {
                return false;
            }
            
            String userId = request.getHeader(USER_ID_HEADER);
            return userId != null && !userId.trim().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get the current HTTP request.
     *
     * @return the current HTTP request, or null if not in request context
     */
    private HttpServletRequest getCurrentRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) 
                RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            log.error("Error getting current request: {}", e.getMessage());
            return null;
        }
    }
}