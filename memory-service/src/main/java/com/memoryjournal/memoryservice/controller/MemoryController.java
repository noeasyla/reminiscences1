package com.memoryjournal.memoryservice.controller;

import com.memoryjournal.common.dto.SuccessResponse;
import com.memoryjournal.memoryservice.dto.MemoryCreateDTO;
import com.memoryjournal.memoryservice.dto.MemoryResponseDTO;
import com.memoryjournal.memoryservice.dto.MemoryUpdateDTO;
import com.memoryjournal.memoryservice.dto.MoodDTO;
import com.memoryjournal.memoryservice.service.MemoryService;
import com.memoryjournal.memoryservice.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * REST controller for memory operations.
 * Provides endpoints for creating, retrieving, updating, deleting memories,
 * and recording moods.
 */
@RestController
@RequestMapping("/api/memories")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Memory Controller", description = "Endpoints for memory creation, retrieval, update, deletion, and mood recording")
public class MemoryController {

    private final MemoryService memoryService;
    private final SecurityUtil securityUtil;

    /**
     * Create a new memory.
     *
     * @param memoryCreateDTO the memory data to create
     * @return the created memory
     */
    @PostMapping
    @Operation(summary = "Create a new memory", description = "Creates a new memory for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Memory created successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<MemoryResponseDTO>> createMemory(
            @Valid @RequestBody MemoryCreateDTO memoryCreateDTO) {
        
        log.info("Creating new memory for user");
        UUID userId = securityUtil.getCurrentUserId();
        
        MemoryResponseDTO createdMemory = memoryService.createMemory(userId, memoryCreateDTO);
        
        SuccessResponse<MemoryResponseDTO> response = new SuccessResponse<>(
                HttpStatus.CREATED.value(),
                "Memory created successfully",
                createdMemory
        );
        
        log.info("Memory created with ID: {}", createdMemory.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get a memory by ID.
     *
     * @param id the memory ID
     * @return the memory
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get memory by ID", description = "Retrieves a specific memory by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Memory retrieved successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - memory belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Memory not found")
    })
    public ResponseEntity<SuccessResponse<MemoryResponseDTO>> getMemory(
            @Parameter(description = "Memory ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Getting memory with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        MemoryResponseDTO memory = memoryService.getMemory(userId, id);
        
        SuccessResponse<MemoryResponseDTO> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Memory retrieved successfully",
                memory
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get paginated list of memories for the authenticated user.
     *
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @param sort sort direction (ASC or DESC, default: DESC)
     * @param sortBy field to sort by (default: createdAt)
     * @return paginated list of memories
     */
    @GetMapping
    @Operation(summary = "Get user memories", description = "Retrieves paginated list of memories for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Memories retrieved successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> getUserMemories(
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort direction (ASC or DESC)")
            @RequestParam(defaultValue = "DESC") String sort,
            @Parameter(description = "Field to sort by")
            @RequestParam(defaultValue = "createdAt") String sortBy) {
        
        log.info("Getting memories for user, page: {}, size: {}", page, size);
        UUID userId = securityUtil.getCurrentUserId();
        
        Sort.Direction direction = Sort.Direction.fromString(sort);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<MemoryResponseDTO> memories = memoryService.getUserMemories(userId, pageable);
        
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                memories.getTotalElements(),
                memories.getTotalPages()
        );
        
        SuccessResponse<Page<MemoryResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Memories retrieved successfully",
                memories,
                paginationMetadata
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Update an existing memory.
     *
     * @param id the memory ID
     * @param memoryUpdateDTO the updated memory data
     * @return the updated memory
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update memory", description = "Updates an existing memory")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Memory updated successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - memory belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Memory not found")
    })
    public ResponseEntity<SuccessResponse<MemoryResponseDTO>> updateMemory(
            @Parameter(description = "Memory ID", required = true)
            @PathVariable UUID id,
            @Valid @RequestBody MemoryUpdateDTO memoryUpdateDTO) {
        
        log.info("Updating memory with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        MemoryResponseDTO updatedMemory = memoryService.updateMemory(userId, id, memoryUpdateDTO);
        
        SuccessResponse<MemoryResponseDTO> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Memory updated successfully",
                updatedMemory
        );
        
        log.info("Memory updated with ID: {}", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a memory.
     *
     * @param id the memory ID
     * @return success response
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete memory", description = "Deletes a memory (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Memory deleted successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - memory belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Memory not found")
    })
    public ResponseEntity<SuccessResponse<Void>> deleteMemory(
            @Parameter(description = "Memory ID", required = true)
            @PathVariable UUID id) {
        
        log.info("Deleting memory with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        memoryService.deleteMemory(userId, id);
        
        SuccessResponse<Void> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Memory deleted successfully",
                null
        );
        
        log.info("Memory deleted with ID: {}", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Record or update mood for a memory.
     *
     * @param id the memory ID
     * @param moodDTO the mood data
     * @return the updated memory
     */
    @PostMapping("/{id}/mood")
    @Operation(summary = "Record mood for memory", description = "Records or updates mood for a memory")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Mood recorded successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid mood data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required"),
        @ApiResponse(responseCode = "403", description = "Forbidden - memory belongs to another user"),
        @ApiResponse(responseCode = "404", description = "Memory not found")
    })
    public ResponseEntity<SuccessResponse<MemoryResponseDTO>> recordMood(
            @Parameter(description = "Memory ID", required = true)
            @PathVariable UUID id,
            @Valid @RequestBody MoodDTO moodDTO) {
        
        log.info("Recording mood for memory with ID: {}", id);
        UUID userId = securityUtil.getCurrentUserId();
        
        MemoryResponseDTO updatedMemory = memoryService.recordMood(userId, id, moodDTO);
        
        SuccessResponse<MemoryResponseDTO> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Mood recorded successfully",
                updatedMemory
        );
        
        log.info("Mood recorded for memory with ID: {}", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by date range.
     *
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated list of memories within date range
     */
    @GetMapping("/search/date")
    @Operation(summary = "Search memories by date range", description = "Searches memories within a specified date range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid date range"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> searchByDateRange(
            @Parameter(description = "Start date (inclusive)", required = true)
            @RequestParam LocalDateTime startDate,
            @Parameter(description = "End date (inclusive)", required = true)
            @RequestParam LocalDateTime endDate,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size) {
        
        log.info("Searching memories by date range: {} to {}", startDate, endDate);
        UUID userId = securityUtil.getCurrentUserId();
        
        Pageable pageable = PageRequest.of(page, size);
        Page<MemoryResponseDTO> memories = memoryService.searchByDateRange(userId, startDate, endDate, pageable);
        
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                memories.getTotalElements(),
                memories.getTotalPages()
        );
        
        SuccessResponse<Page<MemoryResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Search completed successfully",
                memories,
                paginationMetadata
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by mood.
     *
     * @param mood the mood value to search for
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated list of memories with specified mood
     */
    @GetMapping("/search/mood")
    @Operation(summary = "Search memories by mood", description = "Searches memories by mood value")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid mood value"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> searchByMood(
            @Parameter(description = "Mood value", required = true)
            @RequestParam String mood,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size) {
        
        log.info("Searching memories by mood: {}", mood);
        UUID userId = securityUtil.getCurrentUserId();
        
        Pageable pageable = PageRequest.of(page, size);
        Page<MemoryResponseDTO> memories = memoryService.searchByMood(userId, mood, pageable);
        
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                memories.getTotalElements(),
                memories.getTotalPages()
        );
        
        SuccessResponse<Page<MemoryResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Search completed successfully",
                memories,
                paginationMetadata
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by location.
     *
     * @param locationName the location name to search for
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated list of memories with specified location
     */
    @GetMapping("/search/location")
    @Operation(summary = "Search memories by location", description = "Searches memories by location name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid location name"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> searchByLocation(
            @Parameter(description = "Location name", required = true)
            @RequestParam String locationName,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size) {
        
        log.info("Searching memories by location: {}", locationName);
        UUID userId = securityUtil.getCurrentUserId();
        
        Pageable pageable = PageRequest.of(page, size);
        Page<MemoryResponseDTO> memories = memoryService.searchByLocation(userId, locationName, pageable);
        
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                memories.getTotalElements(),
                memories.getTotalPages()
        );
        
        SuccessResponse<Page<MemoryResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Search completed successfully",
                memories,
                paginationMetadata
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by description text.
     *
     * @param searchText the text to search for in descriptions
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated list of memories containing search text
     */
    @GetMapping("/search/description")
    @Operation(summary = "Search memories by description", description = "Searches memories by text in description")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid search text"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> searchByDescription(
            @Parameter(description = "Search text", required = true)
            @RequestParam String searchText,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size) {
        
        log.info("Searching memories by description text: {}", searchText);
        UUID userId = securityUtil.getCurrentUserId();
        
        Pageable pageable = PageRequest.of(page, size);
        Page<MemoryResponseDTO> memories = memoryService.searchByDescription(userId, searchText, pageable);
        
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                memories.getTotalElements(),
                memories.getTotalPages()
        );
        
        SuccessResponse<Page<MemoryResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Search completed successfully",
                memories,
                paginationMetadata
        );
        
        return ResponseEntity.ok(response);
    }
}