package com.memoryjournal.searchservice.controller;

import com.memoryjournal.common.dto.SuccessResponse;
import com.memoryjournal.searchservice.dto.SearchCriteriaDTO;
import com.memoryjournal.searchservice.dto.SearchResponseDTO;
import com.memoryjournal.searchservice.dto.SortDirection;
import com.memoryjournal.searchservice.model.SearchMemory;
import com.memoryjournal.searchservice.service.SearchService;
import com.memoryjournal.searchservice.util.SearchRequestParser;
import com.memoryjournal.searchservice.util.SecurityUtil;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for search operations.
 * Provides endpoints for searching memories by various criteria:
 * - General search with multiple criteria
 * - Time range search
 * - Location search
 * - People search
 * - Event keyword search
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Search Controller", description = "Endpoints for searching memories by time, location, people, events, and combined criteria")
public class SearchController {

    private final SearchService searchService;
    private final SearchRequestParser searchRequestParser;
    private final SecurityUtil securityUtil;

    /**
     * General search with multiple criteria.
     * Supports time range, location, people, events, mood, and pagination.
     *
     * @param fromDateStr start date string (format: yyyy-MM-dd'T'HH:mm:ss)
     * @param toDateStr end date string (format: yyyy-MM-dd'T'HH:mm:ss)
     * @param location location name
     * @param peopleStr comma-separated list of people names
     * @param eventsStr comma-separated list of event keywords
     * @param mood mood value
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @param sortDirectionStr sort direction string (ASC/DESC, default: DESC)
     * @return paginated search results
     */
    @GetMapping
    @Operation(summary = "General search with multiple criteria", 
               description = "Search memories with time range, location, people, events, mood, and pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid search criteria"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<SearchResponseDTO>>> searchMemories(
            @Parameter(description = "Start date (format: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam(required = false) String fromDateStr,
            @Parameter(description = "End date (format: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam(required = false) String toDateStr,
            @Parameter(description = "Location name")
            @RequestParam(required = false) String location,
            @Parameter(description = "Comma-separated list of people names")
            @RequestParam(required = false) String peopleStr,
            @Parameter(description = "Comma-separated list of event keywords")
            @RequestParam(required = false) String eventsStr,
            @Parameter(description = "Mood value")
            @RequestParam(required = false) String mood,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "Sort direction (ASC or DESC)")
            @RequestParam(defaultValue = "DESC") String sortDirectionStr) {
        
        log.info("General search request: fromDate={}, toDate={}, location={}, people={}, events={}, mood={}, page={}, size={}, sort={}",
                fromDateStr, toDateStr, location, peopleStr, eventsStr, mood, page, size, sortDirectionStr);
        
        UUID userId = securityUtil.getCurrentUserId();
        
        // Parse search criteria
        SearchCriteriaDTO criteria = searchRequestParser.parseSearchCriteria(
                fromDateStr, toDateStr, location, peopleStr, eventsStr, mood, page, size, sortDirectionStr);
        
        // Perform search
        Page<SearchMemory> searchResults = searchService.searchMemories(userId.toString(), criteria);
        
        // Convert to DTO
        Page<SearchResponseDTO> responsePage = convertToResponsePage(searchResults);
        
        // Create pagination metadata
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        
        SuccessResponse<Page<SearchResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Search completed successfully",
                responsePage,
                paginationMetadata
        );
        
        log.info("General search completed for user {}: found {} memories", userId, responsePage.getTotalElements());
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by time range.
     *
     * @param fromDateStr start date string (format: yyyy-MM-dd'T'HH:mm:ss)
     * @param toDateStr end date string (format: yyyy-MM-dd'T'HH:mm:ss)
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated search results within time range
     */
    @GetMapping("/time")
    @Operation(summary = "Search by time range", 
               description = "Search memories within a specified time range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid date range"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<SearchResponseDTO>>> searchByTimeRange(
            @Parameter(description = "Start date (format: yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam String fromDateStr,
            @Parameter(description = "End date (format: yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam String toDateStr,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") Integer size) {
        
        log.info("Time range search request: fromDate={}, toDate={}, page={}, size={}", 
                fromDateStr, toDateStr, page, size);
        
        UUID userId = securityUtil.getCurrentUserId();
        
        // Parse dates
        LocalDateTime fromDate = searchRequestParser.parseDateTime(fromDateStr);
        LocalDateTime toDate = searchRequestParser.parseDateTime(toDateStr);
        
        if (fromDate == null || toDate == null) {
            throw new IllegalArgumentException("Both fromDate and toDate must be provided");
        }
        
        // Perform search
        Page<SearchMemory> searchResults = searchService.searchByTimeRange(
                userId.toString(), fromDate, toDate);
        
        // Convert to DTO
        Page<SearchResponseDTO> responsePage = convertToResponsePage(searchResults);
        
        // Create pagination metadata
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        
        SuccessResponse<Page<SearchResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Time range search completed successfully",
                responsePage,
                paginationMetadata
        );
        
        log.info("Time range search completed for user {}: found {} memories", userId, responsePage.getTotalElements());
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by location.
     *
     * @param location location name or partial match
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated search results for location
     */
    @GetMapping("/location")
    @Operation(summary = "Search by location", 
               description = "Search memories associated with a specific location")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid location"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<SearchResponseDTO>>> searchByLocation(
            @Parameter(description = "Location name", required = true)
            @RequestParam String location,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") Integer size) {
        
        log.info("Location search request: location={}, page={}, size={}", location, page, size);
        
        UUID userId = securityUtil.getCurrentUserId();
        
        // Perform search
        Page<SearchMemory> searchResults = searchService.searchByLocation(userId.toString(), location);
        
        // Convert to DTO
        Page<SearchResponseDTO> responsePage = convertToResponsePage(searchResults);
        
        // Create pagination metadata
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        
        SuccessResponse<Page<SearchResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Location search completed successfully",
                responsePage,
                paginationMetadata
        );
        
        log.info("Location search completed for user {}: found {} memories", userId, responsePage.getTotalElements());
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by people tags.
     *
     * @param peopleStr comma-separated list of people names
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated search results for people
     */
    @GetMapping("/people")
    @Operation(summary = "Search by people", 
               description = "Search memories tagged with specific people")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid people list"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<SearchResponseDTO>>> searchByPeople(
            @Parameter(description = "Comma-separated list of people names", required = true)
            @RequestParam String peopleStr,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") Integer size) {
        
        log.info("People search request: people={}, page={}, size={}", peopleStr, page, size);
        
        UUID userId = securityUtil.getCurrentUserId();
        
        // Parse people list
        List<String> people = searchRequestParser.parseCommaSeparatedList(peopleStr);
        if (people.isEmpty()) {
            throw new IllegalArgumentException("At least one person name must be provided");
        }
        
        // Perform search
        Page<SearchMemory> searchResults = searchService.searchByPeople(userId.toString(), people);
        
        // Convert to DTO
        Page<SearchResponseDTO> responsePage = convertToResponsePage(searchResults);
        
        // Create pagination metadata
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        
        SuccessResponse<Page<SearchResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "People search completed successfully",
                responsePage,
                paginationMetadata
        );
        
        log.info("People search completed for user {}: found {} memories", userId, responsePage.getTotalElements());
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories by event keywords.
     *
     * @param eventsStr comma-separated list of event keywords
     * @param page page number (0-based, default: 0)
     * @param size page size (default: 20)
     * @return paginated search results for events
     */
    @GetMapping("/events")
    @Operation(summary = "Search by events", 
               description = "Search memories containing specific event keywords")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid event keywords"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<SearchResponseDTO>>> searchByEvents(
            @Parameter(description = "Comma-separated list of event keywords", required = true)
            @RequestParam String eventsStr,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") Integer size) {
        
        log.info("Events search request: events={}, page={}, size={}", eventsStr, page, size);
        
        UUID userId = securityUtil.getCurrentUserId();
        
        // Parse events list
        List<String> events = searchRequestParser.parseCommaSeparatedList(eventsStr);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("At least one event keyword must be provided");
        }
        
        // Perform search
        Page<SearchMemory> searchResults = searchService.searchByEvents(userId.toString(), events);
        
        // Convert to DTO
        Page<SearchResponseDTO> responsePage = convertToResponsePage(searchResults);
        
        // Create pagination metadata
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                page,
                size,
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        
        SuccessResponse<Page<SearchResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Events search completed successfully",
                responsePage,
                paginationMetadata
        );
        
        log.info("Events search completed for user {}: found {} memories", userId, responsePage.getTotalElements());
        return ResponseEntity.ok(response);
    }

    /**
     * Search memories using SearchCriteriaDTO in request body.
     * Alternative endpoint for complex search criteria.
     *
     * @param criteria search criteria DTO
     * @return paginated search results
     */
    @PostMapping
    @Operation(summary = "Search with criteria DTO", 
               description = "Search memories using SearchCriteriaDTO in request body (for complex criteria)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search completed successfully",
                     content = @Content(schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid search criteria"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<SuccessResponse<Page<SearchResponseDTO>>> searchWithCriteria(
            @Valid @RequestBody SearchCriteriaDTO criteria) {
        
        log.info("Search with criteria DTO request: {}", criteria);
        
        UUID userId = securityUtil.getCurrentUserId();
        
        // Validate criteria
        searchRequestParser.validateSearchCriteria(criteria);
        
        // Perform search
        Page<SearchMemory> searchResults = searchService.searchMemories(userId.toString(), criteria);
        
        // Convert to DTO
        Page<SearchResponseDTO> responsePage = convertToResponsePage(searchResults);
        
        // Create pagination metadata
        SuccessResponse.PaginationMetadata paginationMetadata = new SuccessResponse.PaginationMetadata(
                criteria.getPage(),
                criteria.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
        
        SuccessResponse<Page<SearchResponseDTO>> response = new SuccessResponse<>(
                HttpStatus.OK.value(),
                "Search completed successfully",
                responsePage,
                paginationMetadata
        );
        
        log.info("Search with criteria DTO completed for user {}: found {} memories", 
                userId, responsePage.getTotalElements());
        return ResponseEntity.ok(response);
    }

    /**
     * Converts a Page of SearchMemory entities to a Page of SearchResponseDTO.
     *
     * @param searchMemoryPage page of SearchMemory entities
     * @return page of SearchResponseDTO
     */
    private Page<SearchResponseDTO> convertToResponsePage(Page<SearchMemory> searchMemoryPage) {
        List<SearchResponseDTO> responseList = searchMemoryPage.getContent().stream()
                .map(SearchResponseDTO::fromEntity)
                .collect(Collectors.toList());
        
        return new PageImpl<>(
                responseList,
                searchMemoryPage.getPageable(),
                searchMemoryPage.getTotalElements()
        );
    }
    

}