package com.memoryjournal.apigateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Fallback controller for circuit breaker fallback responses.
 * Provides graceful degradation when services are unavailable.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/auth")
    public ResponseEntity<Map<String, Object>> authFallback() {
        return createFallbackResponse("Authentication Service", 
            "Authentication service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/memory")
    public ResponseEntity<Map<String, Object>> memoryFallback() {
        return createFallbackResponse("Memory Service", 
            "Memory service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/media")
    public ResponseEntity<Map<String, Object>> mediaFallback() {
        return createFallbackResponse("Media Service", 
            "Media service is temporarily unavailable. Please try again later.");
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchFallback() {
        return createFallbackResponse("Search Service", 
            "Search service is temporarily unavailable. Please try again later.");
    }

    /**
     * Create a standardized fallback response.
     */
    private ResponseEntity<Map<String, Object>> createFallbackResponse(String service, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", new Date());
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("error", "Service Unavailable");
        response.put("message", message);
        response.put("service", service);
        response.put("recoverySuggestion", "Please retry after a few moments. If the issue persists, contact support.");
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}