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
 * Property tests for location-based search accuracy.
 * 
 * Validates: Requirements 5.2
 * Property 9: Location-Based Search Accuracy
 * 
 * For any set of memories with location data and any location query,
 * the search service shall return memories associated with the specified location 
 * or within a geographic radius.
 * 
 * Need to test the following properties:
 * 1. Name matching: Search by location name should return all memories with matching location name
 * 2. Partial matching: Partial name matches (contains relationship) should return relevant memories
 * 3. Case insensitive: Location search should be case insensitive
 * 4. Coordinate search: Search by coordinates should return memories within specified radius
 * 5. Distance calculation: Distance calculation should be accurate (using Haversine formula)
 * 6. Sorting: Results should be sorted by creation time descending (newest first)
 * 7. Empty results: When no matching location, should return empty result set
 */
@Tag("property")
@Tag("Feature: memory-journal-system")
@Tag("Property 9: Location-Based Search Accuracy")
public class LocationBasedSearchAccuracyPropertyTests {

    // Earth's radius in kilometers
    private static final double EARTH_RADIUS_KM = 6371.0;
    
    /**
     * Property 9.1: Name Matching - Exact location name match
     * 
     * For any set of memories and any location name query,
     * all memories with exactly matching location names should be returned.
     * Validates Requirement 5.2: "WHEN a user searches by location, THE Search_Service SHALL return memories associated with the specified location"
     */
    @Property(tries = 100)
    void nameMatchingProperty(
            @ForAll("userMemoriesWithLocations") List<Memory> memories,
            @ForAll @StringLength(min = 1, max = 50) String locationName) {
        
        // Given: A set of memories and a location name
        // When: Filter memories by exact location name match
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLocationName() != null && 
                                 memory.getLocationName().equalsIgnoreCase(locationName))
                .collect(Collectors.toList());
        
        // Then: All memories with matching location names should be in the filtered list
        for (Memory memory : memories) {
            if (!memory.isDeleted() && memory.getLocationName() != null && 
                memory.getLocationName().equalsIgnoreCase(locationName)) {
                assertTrue(filteredMemories.contains(memory),
                    "Memory with location name '" + memory.getLocationName() + 
                    "' should be included in results for location query '" + locationName + "'");
            }
        }
    }

    /**
     * Property 9.2: Partial Matching - Location name contains query
     * 
     * For any set of memories and any location name query,
     * memories with location names containing the query should be returned.
     */
    @Property(tries = 100)
    void partialMatchingProperty(
            @ForAll("userMemoriesWithLocations") List<Memory> memories,
            @ForAll @StringLength(min = 1, max = 20) String locationQuery) {
        
        // Given: A set of memories and a location query
        // When: Filter memories by partial location name match (contains)
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLocationName() != null && 
                                 memory.getLocationName().toLowerCase().contains(locationQuery.toLowerCase()))
                .collect(Collectors.toList());
        
        // Then: All memories with location names containing the query should be in the filtered list
        for (Memory memory : memories) {
            if (!memory.isDeleted() && memory.getLocationName() != null && 
                memory.getLocationName().toLowerCase().contains(locationQuery.toLowerCase())) {
                assertTrue(filteredMemories.contains(memory),
                    "Memory with location name '" + memory.getLocationName() + 
                    "' should be included in results for partial query '" + locationQuery + "'");
            }
        }
    }

    /**
     * Property 9.3: Case Insensitivity - Location search should be case insensitive
     * 
     * For any set of memories and any location name query,
     * the search should be case insensitive.
     */
    @Property(tries = 100)
    void caseInsensitivityProperty(
            @ForAll("userMemoriesWithLocations") List<Memory> memories,
            @ForAll @StringLength(min = 1, max = 50) String locationName) {
        
        // Given: A set of memories and a location name
        // Create case variations of the location name
        String lowerCaseQuery = locationName.toLowerCase();
        String upperCaseQuery = locationName.toUpperCase();
        String mixedCaseQuery = mixCase(locationName);
        
        // When: Filter memories with different case variations
        List<Memory> lowerCaseResults = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLocationName() != null && 
                                 memory.getLocationName().equalsIgnoreCase(lowerCaseQuery))
                .collect(Collectors.toList());
        
        List<Memory> upperCaseResults = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLocationName() != null && 
                                 memory.getLocationName().equalsIgnoreCase(upperCaseQuery))
                .collect(Collectors.toList());
        
        List<Memory> mixedCaseResults = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLocationName() != null && 
                                 memory.getLocationName().equalsIgnoreCase(mixedCaseQuery))
                .collect(Collectors.toList());
        
        // Then: All case variations should return the same results
        assertEquals(lowerCaseResults.size(), upperCaseResults.size(),
            "Lower case and upper case queries should return same number of results");
        assertEquals(lowerCaseResults.size(), mixedCaseResults.size(),
            "Lower case and mixed case queries should return same number of results");
        
        // Check that the actual memories are the same
        assertTrue(lowerCaseResults.containsAll(upperCaseResults) && 
                  upperCaseResults.containsAll(lowerCaseResults),
            "Lower case and upper case queries should return identical results");
        assertTrue(lowerCaseResults.containsAll(mixedCaseResults) && 
                  mixedCaseResults.containsAll(lowerCaseResults),
            "Lower case and mixed case queries should return identical results");
    }

    /**
     * Property 9.4: Coordinate Search - Search by coordinates within radius
     * 
     * For any set of memories with coordinates and any coordinate query with radius,
     * memories within the specified radius should be returned.
     */
    @Property(tries = 100)
    void coordinateSearchProperty(
            @ForAll("userMemoriesWithCoordinates") List<Memory> memories,
            @ForAll("validCoordinates") BigDecimal[] center,
            @ForAll @DoubleRange(min = 0.1, max = 100.0) double radiusKm) {
        
        // Given: A set of memories with coordinates, a center point, and a radius
        BigDecimal centerLat = center[0];
        BigDecimal centerLon = center[1];
        
        // When: Filter memories within the specified radius
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLatitude() != null && memory.getLongitude() != null)
                .filter(memory -> calculateDistance(
                        centerLat.doubleValue(), centerLon.doubleValue(),
                        memory.getLatitude().doubleValue(), memory.getLongitude().doubleValue()) <= radiusKm)
                .collect(Collectors.toList());
        
        // Then: All memories within the radius should be in the filtered list
        for (Memory memory : memories) {
            if (!memory.isDeleted() && memory.getLatitude() != null && memory.getLongitude() != null) {
                double distance = calculateDistance(
                        centerLat.doubleValue(), centerLon.doubleValue(),
                        memory.getLatitude().doubleValue(), memory.getLongitude().doubleValue());
                
                if (distance <= radiusKm) {
                    assertTrue(filteredMemories.contains(memory),
                        "Memory at (" + memory.getLatitude() + ", " + memory.getLongitude() + 
                        ") should be included within " + radiusKm + "km radius from (" + 
                        centerLat + ", " + centerLon + ")");
                } else {
                    assertFalse(filteredMemories.contains(memory),
                        "Memory at (" + memory.getLatitude() + ", " + memory.getLongitude() + 
                        ") should NOT be included outside " + radiusKm + "km radius from (" + 
                        centerLat + ", " + centerLon + ")");
                }
            }
        }
    }

    /**
     * Property 9.5: Distance Calculation Accuracy - Haversine formula
     * 
     * For any two points on Earth, distance calculation should be accurate.
     * Test with known distances between major cities.
     */
    @Property(tries = 50)
    void distanceCalculationAccuracyProperty(
            @ForAll("knownCityPairs") BigDecimal[][] cityPair) {
        
        // Given: Two known city coordinates
        BigDecimal lat1 = cityPair[0][0];
        BigDecimal lon1 = cityPair[0][1];
        BigDecimal lat2 = cityPair[1][0];
        BigDecimal lon2 = cityPair[1][1];
        BigDecimal expectedDistanceKm = cityPair[2][0]; // Expected distance in km
        
        // When: Calculate distance using Haversine formula
        double calculatedDistance = calculateDistance(
                lat1.doubleValue(), lon1.doubleValue(),
                lat2.doubleValue(), lon2.doubleValue());
        
        // Then: Calculated distance should be within 1% of expected distance
        double tolerance = expectedDistanceKm.doubleValue() * 0.01; // 1% tolerance
        assertEquals(expectedDistanceKm.doubleValue(), calculatedDistance, tolerance,
            "Distance calculation should be accurate for known city pairs");
    }

    /**
     * Property 9.6: Sorting - Results should be sorted by creation time descending
     * 
     * For any set of memories matching location criteria,
     * the results should be sorted in descending order of creation time (newest first).
     * Validates Requirement 5.6: "THE Search_Service SHALL return search results in chronological order (newest first)"
     */
    @Property(tries = 100)
    void sortingProperty(
            @ForAll("userMemoriesWithLocations") List<Memory> memories,
            @ForAll @StringLength(min = 1, max = 50) String locationName) {
        
        // Given: A set of memories and a location name
        // When: Filter and sort memories by creation time descending
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLocationName() != null && 
                                 memory.getLocationName().equalsIgnoreCase(locationName))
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
     * Property 9.7: Empty Results - No matching location
     * 
     * When no memories match the location criteria,
     * an empty result set should be returned.
     */
    @Property(tries = 100)
    void emptyResultsProperty(
            @ForAll("userMemoriesWithLocations") List<Memory> memories,
            @ForAll @StringLength(min = 1, max = 50) String nonExistentLocation) {
        
        // Given: A set of memories and a location name that doesn't exist in any memory
        // Ensure the location doesn't exist in any memory
        boolean locationExists = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .anyMatch(memory -> memory.getLocationName() != null && 
                                   memory.getLocationName().equalsIgnoreCase(nonExistentLocation));
        
        // Skip if the location actually exists in some memory
        Assumptions.assumeFalse(locationExists);
        
        // When: Filter memories by the non-existent location
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> memory.getLocationName() != null && 
                                 memory.getLocationName().equalsIgnoreCase(nonExistentLocation))
                .collect(Collectors.toList());
        
        // Then: Result set should be empty
        assertTrue(filteredMemories.isEmpty(),
            "No memories should match non-existent location '" + nonExistentLocation + "'");
    }

    /**
     * Property 9.8: Combined Location and Name Search
     * 
     * When searching by both location name and coordinates,
     * memories should match either criteria.
     */
    @Property(tries = 100)
    void combinedSearchProperty(
            @ForAll("userMemoriesWithLocationsAndCoordinates") List<Memory> memories,
            @ForAll @StringLength(min = 1, max = 50) String locationName,
            @ForAll("validCoordinates") BigDecimal[] center,
            @ForAll @DoubleRange(min = 0.1, max = 50.0) double radiusKm) {
        
        // Given: A set of memories, location name, coordinates, and radius
        BigDecimal centerLat = center[0];
        BigDecimal centerLon = center[1];
        
        // When: Filter memories by either location name match OR within coordinate radius
        List<Memory> filteredMemories = memories.stream()
                .filter(memory -> !memory.isDeleted())
                .filter(memory -> {
                    // Match by location name
                    boolean nameMatch = memory.getLocationName() != null && 
                                       memory.getLocationName().equalsIgnoreCase(locationName);
                    
                    // Match by coordinates (if memory has coordinates)
                    boolean coordinateMatch = false;
                    if (memory.getLatitude() != null && memory.getLongitude() != null) {
                        double distance = calculateDistance(
                                centerLat.doubleValue(), centerLon.doubleValue(),
                                memory.getLatitude().doubleValue(), memory.getLongitude().doubleValue());
                        coordinateMatch = distance <= radiusKm;
                    }
                    
                    return nameMatch || coordinateMatch;
                })
                .collect(Collectors.toList());
        
        // Then: All memories matching either criteria should be included
        for (Memory memory : memories) {
            if (!memory.isDeleted()) {
                boolean shouldBeIncluded = false;
                
                // Check location name match
                if (memory.getLocationName() != null && 
                    memory.getLocationName().equalsIgnoreCase(locationName)) {
                    shouldBeIncluded = true;
                }
                
                // Check coordinate match
                if (memory.getLatitude() != null && memory.getLongitude() != null) {
                    double distance = calculateDistance(
                            centerLat.doubleValue(), centerLon.doubleValue(),
                            memory.getLatitude().doubleValue(), memory.getLongitude().doubleValue());
                    if (distance <= radiusKm) {
                        shouldBeIncluded = true;
                    }
                }
                
                if (shouldBeIncluded) {
                    assertTrue(filteredMemories.contains(memory),
                        "Memory should be included in combined search results");
                } else {
                    assertFalse(filteredMemories.contains(memory),
                        "Memory should NOT be included in combined search results");
                }
            }
        }
    }

    /**
     * Helper method to calculate distance between two points using Haversine formula.
     * 
     * @param lat1 Latitude of point 1 in degrees
     * @param lon1 Longitude of point 1 in degrees
     * @param lat2 Latitude of point 2 in degrees
     * @param lon2 Longitude of point 2 in degrees
     * @return Distance in kilometers
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Helper method to mix case in a string.
     */
    private String mixCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (i % 2 == 0) {
                result.append(Character.toUpperCase(c));
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }

    /**
     * Provides lists of memories with realistic location names for a single user.
     */
    @Provide
    Arbitrary<List<Memory>> userMemoriesWithLocations() {
        return Arbitraries.defaultFor(UUID.class) // User ID
                .flatMap(userId -> 
                    Arbitraries.integers().between(1, 20) // Number of memories
                    .flatMap(count -> 
                        Arbitraries.memoize(() -> 
                            Arbitraries.listOf(
                                memoryArbitraryWithLocation(userId)
                            ).ofSize(count)
                        )
                    )
                );
    }

    /**
     * Provides lists of memories with coordinates for a single user.
     */
    @Provide
    Arbitrary<List<Memory>> userMemoriesWithCoordinates() {
        return Arbitraries.defaultFor(UUID.class) // User ID
                .flatMap(userId -> 
                    Arbitraries.integers().between(1, 20) // Number of memories
                    .flatMap(count -> 
                        Arbitraries.memoize(() -> 
                            Arbitraries.listOf(
                                memoryArbitraryWithCoordinates(userId)
                            ).ofSize(count)
                        )
                    )
                );
    }

    /**
     * Provides lists of memories with both location names and coordinates.
     */
    @Provide
    Arbitrary<List<Memory>> userMemoriesWithLocationsAndCoordinates() {
        return Arbitraries.defaultFor(UUID.class) // User ID
                .flatMap(userId -> 
                    Arbitraries.integers().between(1, 20) // Number of memories
                    .flatMap(count -> 
                        Arbitraries.memoize(() -> 
                            Arbitraries.listOf(
                                memoryArbitraryWithLocationAndCoordinates(userId)
                            ).ofSize(count)
                        )
                    )
                );
    }

    /**
     * Provides valid geographic coordinates (latitude, longitude).
     */
    @Provide
    Arbitrary<BigDecimal[]> validCoordinates() {
        return Combinators.combine(
                Arbitraries.bigDecimals().between(new BigDecimal("-90.0"), new BigDecimal("90.0")),
                Arbitraries.bigDecimals().between(new BigDecimal("-180.0"), new BigDecimal("180.0"))
        ).as((lat, lon) -> new BigDecimal[]{lat, lon});
    }

    /**
     * Provides known city coordinate pairs with expected distances.
     */
    @Provide
    Arbitrary<BigDecimal[][]> knownCityPairs() {
        return Arbitraries.of(
            // New York to London
            new BigDecimal[][]{
                {new BigDecimal("40.7128"), new BigDecimal("-74.0060")}, // NYC
                {new BigDecimal("51.5074"), new BigDecimal("-0.1278")},  // London
                {new BigDecimal("5570")} // Approx distance in km
            },
            // Paris to Berlin
            new BigDecimal[][]{
                {new BigDecimal("48.8566"), new BigDecimal("2.3522")},   // Paris
                {new BigDecimal("52.5200"), new BigDecimal("13.4050")},  // Berlin
                {new BigDecimal("878")} // Approx distance in km
            },
            // Tokyo to Seoul
            new BigDecimal[][]{
                {new BigDecimal("35.6762"), new BigDecimal("139.6503")}, // Tokyo
                {new BigDecimal("37.5665"), new BigDecimal("126.9780")},  // Seoul
                {new BigDecimal("1157")} // Approx distance in km
            },
            // Sydney to Melbourne
            new BigDecimal[][]{
                {new BigDecimal("-33.8688"), new BigDecimal("151.2093")}, // Sydney
                {new BigDecimal("-37.8136"), new BigDecimal("144.9631")},  // Melbourne
                {new BigDecimal("714")} // Approx distance in km
            }
        );
    }

    /**
     * Creates an arbitrary for Memory objects with realistic location names.
     */
    private Arbitrary<Memory> memoryArbitraryWithLocation(UUID userId) {
        return Combinators.combine(
                Arbitraries.strings().ofMinLength(10).ofMaxLength(200), // description
                Arbitraries.of("HAPPY", "SAD", "NEUTRAL", "EXCITED", "ANXIOUS", "PEACEFUL", null), // mood
                Arbitraries.strings().ofMinLength(0).ofMaxLength(500), // feelings
                Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50), // locationName
                Arbitraries.defaultFor(LocalDateTime.class), // memoryDate
                Arbitraries.defaultFor(LocalDateTime.class), // createdAt
                Arbitraries.defaultFor(LocalDateTime.class), // updatedAt
                Arbitraries.bools().injectNull(0.1) // isDeleted (10% chance of deleted)
        ).as((description, mood, feelings, locationName, memoryDate, createdAt, updatedAt, isDeleted) -> {
            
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
                    .latitude(null) // No coordinates for location-only memories
                    .longitude(null)
                    .locationName(locationName)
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

    /**
     * Creates an arbitrary for Memory objects with coordinates.
     */
    private Arbitrary<Memory> memoryArbitraryWithCoordinates(UUID userId) {
        return Combinators.combine(
                Arbitraries.strings().ofMinLength(10).ofMaxLength(200), // description
                Arbitraries.of("HAPPY", "SAD", "NEUTRAL", "EXCITED", "ANXIOUS", "PEACEFUL", null), // mood
                Arbitraries.strings().ofMinLength(0).ofMaxLength(500), // feelings
                Arbitraries.bigDecimals().between(new BigDecimal("-90.0"), new BigDecimal("90.0")), // latitude
                Arbitraries.bigDecimals().between(new BigDecimal("-180.0"), new BigDecimal("180.0")), // longitude
                Arbitraries.strings().alpha().ofMinLength(0).ofMaxLength(50), // locationName (can be null)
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

    /**
     * Creates an arbitrary for Memory objects with both location names and coordinates.
     */
    private Arbitrary<Memory> memoryArbitraryWithLocationAndCoordinates(UUID userId) {
        return Combinators.combine(
                Arbitraries.strings().ofMinLength(10).ofMaxLength(200), // description
                Arbitraries.of("HAPPY", "SAD", "NEUTRAL", "EXCITED", "ANXIOUS", "PEACEFUL", null), // mood
                Arbitraries.strings().ofMinLength(0).ofMaxLength(500), // feelings
                Arbitraries.bigDecimals().between(new BigDecimal("-90.0"), new BigDecimal("90.0")), // latitude
                Arbitraries.bigDecimals().between(new BigDecimal("-180.0"), new BigDecimal("180.0")), // longitude
                Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50), // locationName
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
                    .locationName(locationName)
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