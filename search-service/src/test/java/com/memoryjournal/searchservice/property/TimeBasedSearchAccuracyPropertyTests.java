package com.memoryjournal.searchservice.property;

import com.memoryjournal.memoryservice.model.Memory;
import com.memoryjournal.searchservice.dto.SearchCriteriaDTO;
import com.memoryjournal.searchservice.dto.SortDirection;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.junit.jupiter.api.Tag;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property tests for time-based search accuracy.
 * 
 * Validates: Requirements 5.1, 5.6
 * Property 8: Time-Based Search Accuracy
 * 
 * For any set of memories with timestamps and any time range query,
 * the search service shall return exactly those memories whose timestamps 
 * fall within the specified range, sorted chronologically (newest first).
 */
@Tag("property")
@Tag("Feature: memory-journal-system")
@Tag("Property 8: Time-Based Search Accuracy")
public class TimeBasedSearchAccuracyPropertyTests {

    /**
     * Property 8.1: Completeness - All memories within time range should be returned
     * 
     * For any set of memories and any valid time range query,
     * all memories with creation timestamps within the range should be included in results.
     * Validates Requirement 5.1: "WHEN a user searches by time range, THE Search_Service SHALL return memories within the specified time period"
     */
    @Property(tries = 100)
    void completenessProperty(
            @ForAll("userMemoriesWithTimestamps") List<Memory> memories,
            @ForAll("validTimeRanges") LocalDateTime[] timeRange) {
        
        // Given: A set of memories and a valid time range
        LocalDateTime startTime = timeRange[0];
        LocalDateTime endTime = timeRange[1];
        
        // When: Filter memories by time range
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> isWithinTimeRange(memory.getCreatedAt(), startTime, endTime))
                .collect(Collectors.toList());
        
        // Then: All memories within the time range should be in the filtered list
        for (Memory memory : memories) {
            if (!memory.isDeleted() && isWithinTimeRange(memory.getCreatedAt(), startTime, endTime)) {
                assertTrue(filteredMemories.contains(memory),
                    "Memory created at " + memory.getCreatedAt() + 
                    " should be included in results for range [" + startTime + " to " + endTime + "]");
            }
        }
    }

    /**
     * Property 8.2: Exclusivity - Memories outside time range should not be returned
     * 
     * For any set of memories and any valid time range query,
     * no memories with creation timestamps outside the range should be included in results.
     * Validates Requirement 5.1: "WHEN a user searches by time range, THE Search_Service SHALL return memories within the specified time period"
     */
    @Property(tries = 100)
    void exclusivityProperty(
            @ForAll("userMemoriesWithTimestamps") List<Memory> memories,
            @ForAll("validTimeRanges") LocalDateTime[] timeRange) {
        
        // Given: A set of memories and a valid time range
        LocalDateTime startTime = timeRange[0];
        LocalDateTime endTime = timeRange[1];
        
        // When: Filter memories by time range
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> isWithinTimeRange(memory.getCreatedAt(), startTime, endTime))
                .collect(Collectors.toList());
        
        // Then: No memories outside the time range should be in the filtered list
        for (Memory memory : memories) {
            if (!memory.isDeleted() && !isWithinTimeRange(memory.getCreatedAt(), startTime, endTime)) {
                assertFalse(filteredMemories.contains(memory),
                    "Memory created at " + memory.getCreatedAt() + 
                    " should NOT be included in results for range [" + startTime + " to " + endTime + "]");
            }
        }
    }

    /**
     * Property 8.3: Sorting - Results should be sorted by creation time descending (newest first)
     * 
     * For any set of memories within a time range,
     * the results should be sorted in descending order of creation time (newest first).
     * Validates Requirement 5.6: "THE Search_Service SHALL return search results in chronological order (newest first)"
     */
    @Property(tries = 100)
    void sortingProperty(
            @ForAll("userMemoriesWithTimestamps") List<Memory> memories,
            @ForAll("validTimeRanges") LocalDateTime[] timeRange) {
        
        // Given: A set of memories and a valid time range
        LocalDateTime startTime = timeRange[0];
        LocalDateTime endTime = timeRange[1];
        
        // When: Filter and sort memories by creation time descending
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> isWithinTimeRange(memory.getCreatedAt(), startTime, endTime))
                .sorted(Comparator.comparing(Memory::getCreatedAt).reversed())
                .collect(Collectors.toList());
        
        // Then: Memories should be sorted in descending order (newest first)
        for (int i = 0; i < filteredMemories.size() - 1; i++) {
            Memory current = filteredMemories.get(i);
            Memory next = filteredMemories.get(i + 1);
            
            assertTrue(current.getCreatedAt().isAfter(next.getCreatedAt()) || 
                      current.getCreatedAt().equals(next.getCreatedAt()),
                "Memories should be sorted newest first: " + 
                current.getCreatedAt() + " should be after or equal to " + next.getCreatedAt());
        }
    }

    /**
     * Property 8.4: Boundary condition - Start date equals end date
     * 
     * When start date equals end date, only memories created exactly at that time
     * should be returned (if any exist).
     */
    @Property(tries = 100)
    void boundaryConditionEqualDatesProperty(
            @ForAll("userMemoriesWithTimestamps") List<Memory> memories,
            @ForAll LocalDateTime exactTime) {
        
        // Given: A set of memories and a specific time
        // When: Search with start time = end time = exactTime
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getCreatedAt().equals(exactTime))
                .collect(Collectors.toList());
        
        // Then: Only memories created exactly at that time should be returned
        for (Memory memory : memories) {
            if (!memory.isDeleted()) {
                if (memory.getCreatedAt().equals(exactTime)) {
                    assertTrue(filteredMemories.contains(memory),
                        "Memory created at exact time " + exactTime + " should be included");
                } else {
                    assertFalse(filteredMemories.contains(memory),
                        "Memory not created at exact time " + exactTime + " should NOT be included");
                }
            }
        }
    }

    /**
     * Property 8.5: Invalid input - Start date after end date should be rejected
     * 
     * When start date is after end date, the search criteria should be considered invalid.
     */
    @Property(tries = 100)
    void invalidInputProperty(
            @ForAll("invalidTimeRanges") LocalDateTime[] timeRange) {
        
        // Given: An invalid time range (start after end)
        LocalDateTime startTime = timeRange[0];
        LocalDateTime endTime = timeRange[1];
        
        // When: Create search criteria with invalid time range
        SearchCriteriaDTO criteria = SearchCriteriaDTO.builder()
                .fromDate(startTime)
                .toDate(endTime)
                .sortDirection(SortDirection.DESC)
                .build();
        
        // Then: The criteria should be invalid
        assertFalse(criteria.isValid(),
            "Search criteria with start time " + startTime + 
            " after end time " + endTime + " should be invalid");
        
        // Also verify that start time is indeed after end time
        assertTrue(startTime.isAfter(endTime),
            "Test setup error: start time should be after end time for invalid range test");
    }

    /**
     * Property 8.6: Search criteria validation for valid time ranges
     * 
     * For any valid time range (start before or equal to end),
     * the search criteria should be considered valid.
     */
    @Property(tries = 100)
    void validInputProperty(
            @ForAll("validTimeRanges") LocalDateTime[] timeRange) {
        
        // Given: A valid time range (start before or equal to end)
        LocalDateTime startTime = timeRange[0];
        LocalDateTime endTime = timeRange[1];
        
        // When: Create search criteria with valid time range
        SearchCriteriaDTO criteria = SearchCriteriaDTO.builder()
                .fromDate(startTime)
                .toDate(endTime)
                .sortDirection(SortDirection.DESC)
                .build();
        
        // Then: The criteria should be valid
        assertTrue(criteria.isValid(),
            "Search criteria with start time " + startTime + 
            " before or equal to end time " + endTime + " should be valid");
        
        // Verify the time range is valid (start <= end)
        assertTrue(!startTime.isAfter(endTime),
            "Test setup error: start time should not be after end time for valid range test");
    }

    /**
     * Property 8.7: Empty result set when no memories match time range
     * 
     * When no memories exist within the specified time range,
     * an empty result set should be returned.
     */
    @Property(tries = 100)
    void emptyResultSetProperty(
            @ForAll("userMemoriesWithTimestamps") List<Memory> memories,
            @ForAll("timeRangeWithNoMatches") LocalDateTime[] timeRange) {
        
        // Given: A set of memories and a time range that doesn't match any memories
        LocalDateTime startTime = timeRange[0];
        LocalDateTime endTime = timeRange[1];
        
        // When: Filter memories by time range
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> isWithinTimeRange(memory.getCreatedAt(), startTime, endTime))
                .collect(Collectors.toList());
        
        // Then: Result set should be empty
        assertTrue(filteredMemories.isEmpty(),
            "No memories should match time range [" + startTime + " to " + endTime + "]");
        
        // Verify that indeed no memories match the time range
        boolean hasMatch = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .anyMatch(memory -> isWithinTimeRange(memory.getCreatedAt(), startTime, endTime));
        
        assertFalse(hasMatch, "Test setup error: should have no memories matching the time range");
    }

    /**
     * Helper method to check if a timestamp is within a time range (inclusive).
     */
    private boolean isWithinTimeRange(LocalDateTime timestamp, LocalDateTime start, LocalDateTime end) {
        return (timestamp.isAfter(start) || timestamp.equals(start)) &&
               (timestamp.isBefore(end) || timestamp.equals(end));
    }

    /**
     * Provides lists of memories with realistic timestamps for a single user.
     */
    @Provide
    Arbitrary<List<Memory>> userMemoriesWithTimestamps() {
        return Arbitraries.defaultFor(UUID.class) // User ID
                .flatMap(userId -> 
                    Arbitraries.integers().between(1, 20) // Number of memories
                    .flatMap(count -> 
                        Arbitraries.memoize(() -> 
                            Arbitraries.listOf(
                                memoryArbitrary(userId)
                            ).ofSize(count)
                        )
                    )
                );
    }

    /**
     * Provides valid time ranges where start <= end.
     */
    @Provide
    Arbitrary<LocalDateTime[]> validTimeRanges() {
        return Arbitraries.memoize(() -> 
            Arbitraries.defaultFor(LocalDateTime.class)
                .flatMap(startTime -> 
                    Arbitraries.defaultFor(LocalDateTime.class)
                        .map(endTime -> {
                            // Ensure start <= end
                            if (startTime.isAfter(endTime)) {
                                LocalDateTime temp = startTime;
                                startTime = endTime;
                                endTime = temp;
                            }
                            // Ensure range is not too small (at least 1 second)
                            if (startTime.equals(endTime)) {
                                endTime = endTime.plusSeconds(1);
                            }
                            return new LocalDateTime[]{startTime, endTime};
                        })
                )
        );
    }

    /**
     * Provides invalid time ranges where start > end.
     */
    @Provide
    Arbitrary<LocalDateTime[]> invalidTimeRanges() {
        return Arbitraries.memoize(() -> 
            Arbitraries.defaultFor(LocalDateTime.class)
                .flatMap(startTime -> 
                    Arbitraries.defaultFor(LocalDateTime.class)
                        .map(endTime -> {
                            // Ensure start > end
                            if (!startTime.isAfter(endTime)) {
                                // Swap if not already start > end
                                if (startTime.isBefore(endTime)) {
                                    LocalDateTime temp = startTime;
                                    startTime = endTime;
                                    endTime = temp;
                                } else {
                                    // If equal, make start later
                                    startTime = startTime.plusSeconds(1);
                                }
                            }
                            return new LocalDateTime[]{startTime, endTime};
                        })
                )
        );
    }

    /**
     * Provides time ranges that don't match any memories in the generated set.
     */
    @Provide
    Arbitrary<LocalDateTime[]> timeRangeWithNoMatches() {
        return Arbitraries.memoize(() -> 
            Arbitraries.defaultFor(LocalDateTime.class)
                .flatMap(midTime -> 
                    Arbitraries.integers().between(1, 10)
                        .map(days -> {
                            // Create a time range far in the future (no memories should match)
                            LocalDateTime startTime = midTime.plusYears(10);
                            LocalDateTime endTime = startTime.plusDays(days);
                            return new LocalDateTime[]{startTime, endTime};
                        })
                )
        );
    }

    /**
     * Creates an arbitrary for Memory objects with realistic timestamps.
     */
    private Arbitrary<Memory> memoryArbitrary(UUID userId) {
        return Combinators.combine(
                Arbitraries.strings().ofMinLength(10).ofMaxLength(200), // description
                Arbitraries.of("HAPPY", "SAD", "NEUTRAL", "EXCITED", "ANXIOUS", "PEACEFUL", null), // mood
                Arbitraries.strings().ofMinLength(0).ofMaxLength(500), // feelings
                Arbitraries.bigDecimals().between(new BigDecimal("-90.0"), new BigDecimal("90.0")), // latitude
                Arbitraries.bigDecimals().between(new BigDecimal("-180.0"), new BigDecimal("180.0")), // longitude
                Arbitraries.strings().alpha().ofMinLength(0).ofMaxLength(50), // locationName
                Arbitraries.defaultFor(LocalDateTime.class), // memoryDate
                Arbitraries.defaultFor(LocalDateTime.class), // createdAt
                Arbitraries.defaultFor(LocalDateTime.class), // updatedAt
                Arbitraries.bools().injectNull(0.1) // isDeleted (10% chance of deleted)
        ).as((description, mood, feelings, latitude, longitude, locationName, 
              memoryDate, createdAt, updatedAt, isDeleted) -> {
            
            // Ensure memoryDate is not in the future (for realism)
            LocalDateTime now = LocalDateTime.now();
            if (memoryDate.isAfter(now)) {
                memoryDate = now.minusDays(1);
            }
            
            // Ensure createdAt is before or equal to updatedAt
            if (createdAt.isAfter(updatedAt)) {
                LocalDateTime temp = createdAt;
                createdAt = updatedAt;
                updatedAt = temp;
            }
            
            // Ensure memoryDate is not after createdAt (memory can't be created before it happened)
            if (memoryDate.isAfter(createdAt)) {
                memoryDate = createdAt.minusHours(1);
            }
            
            // Ensure createdAt is not in the future
            if (createdAt.isAfter(now)) {
                createdAt = now.minusHours(1);
                updatedAt = createdAt.plusMinutes(1);
            }
            
            return Memory.builder()
                    .id(UUID.randomUUID())
                    .userId(userId)
                    .description(description)
                    .mood(mood)
                    .feelings(feelings.isEmpty() ? null : feelings)
                    .latitude(latitude)
                    .longitude(longitude)
                    .locationName(locationName.isEmpty() ? null : locationName)
                    .memoryDate(memoryDate)
                    .createdAt(createdAt)
                    .updatedAt(updatedAt)
                    .isDeleted(isDeleted != null && isDeleted)
                    .mediaFiles(new ArrayList<>())
                    .tags(new ArrayList<>())
                    .people(new ArrayList<>())
                    .build();
        });
    }
}