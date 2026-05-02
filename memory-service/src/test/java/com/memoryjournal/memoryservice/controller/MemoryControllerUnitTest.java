package com.memoryjournal.memoryservice.controller;

import com.memoryjournal.common.dto.SuccessResponse;
import com.memoryjournal.memoryservice.dto.*;
import com.memoryjournal.memoryservice.exception.MemoryAccessDeniedException;
import com.memoryjournal.memoryservice.exception.MemoryNotFoundException;
import com.memoryjournal.memoryservice.service.MemoryService;
import com.memoryjournal.memoryservice.util.SecurityUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MemoryController.
 * 
 * These tests mock all dependencies to test the controller in isolation.
 * 
 * Validates: Requirements 7.1, 7.2
 * - 7.1: Test suite includes unit tests covering normal operation
 * - 7.2: Test suite includes unit tests covering edge cases and error conditions
 * 
 * Also validates: Requirements 2.1, 2.3, 2.5, 4.1, 4.2, 4.3
 * - 2.1: Memory creation with timestamp and metadata
 * - 2.3: Memory update preserves creation timestamp
 * - 2.5: Authorization validation for memory operations
 * - 4.1: Standardized mood values
 * - 4.2: Feelings storage
 * - 4.3: Mood and feelings association with memory
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MemoryController Unit Tests")
class MemoryControllerUnitTest {

    @Mock
    private MemoryService memoryService;

    @Mock
    private SecurityUtil securityUtil;

    @InjectMocks
    private MemoryController memoryController;

    private static final UUID TEST_USER_ID = UUID.randomUUID();
    private static final UUID TEST_MEMORY_ID = UUID.randomUUID();
    private static final String TEST_DESCRIPTION = "A wonderful day at the beach";
    private static final String TEST_MOOD = "HAPPY";
    private static final String TEST_FEELINGS = "Excited and joyful";
    private static final BigDecimal TEST_LATITUDE = new BigDecimal("40.712776");
    private static final BigDecimal TEST_LONGITUDE = new BigDecimal("-74.005974");
    private static final String TEST_LOCATION_NAME = "New York City";
    private static final LocalDateTime TEST_MEMORY_DATE = LocalDateTime.now();
    private static final LocalDateTime TEST_START_DATE = LocalDateTime.now().minusDays(7);
    private static final LocalDateTime TEST_END_DATE = LocalDateTime.now();

    @BeforeEach
    void setUp() {
        when(securityUtil.getCurrentUserId()).thenReturn(TEST_USER_ID);
    }

    @Nested
    @DisplayName("Create Memory Endpoint Tests")
    class CreateMemoryTests {

        @Test
        @DisplayName("Create memory with valid data should return success response")
        void createMemory_ValidData_ReturnsSuccessResponse() {
            // Given
            MemoryCreateDTO createDTO = MemoryCreateDTO.builder()
                    .description(TEST_DESCRIPTION)
                    .mood(TEST_MOOD)
                    .feelings(TEST_FEELINGS)
                    .latitude(TEST_LATITUDE)
                    .longitude(TEST_LONGITUDE)
                    .locationName(TEST_LOCATION_NAME)
                    .memoryDate(TEST_MEMORY_DATE)
                    .tagNames(List.of("vacation", "beach"))
                    .peopleNames(List.of("John", "Jane"))
                    .build();

            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .mood(TEST_MOOD)
                    .feelings(TEST_FEELINGS)
                    .latitude(TEST_LATITUDE)
                    .longitude(TEST_LONGITUDE)
                    .locationName(TEST_LOCATION_NAME)
                    .memoryDate(TEST_MEMORY_DATE)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class)))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.createMemory(createDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(201, successResponse.getStatus());
            assertEquals("Memory created successfully", successResponse.getMessage());
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertEquals(TEST_MEMORY_ID, memoryResponse.getId());
            assertEquals(TEST_DESCRIPTION, memoryResponse.getDescription());
            assertEquals(TEST_MOOD, memoryResponse.getMood());
            assertEquals(TEST_FEELINGS, memoryResponse.getFeelings());
            assertEquals(TEST_LATITUDE, memoryResponse.getLatitude());
            assertEquals(TEST_LONGITUDE, memoryResponse.getLongitude());
            assertEquals(TEST_LOCATION_NAME, memoryResponse.getLocationName());
            assertEquals(TEST_MEMORY_DATE, memoryResponse.getMemoryDate());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class));
        }

        @Test
        @DisplayName("Create memory with minimal data should return success response")
        void createMemory_MinimalData_ReturnsSuccessResponse() {
            // Given
            MemoryCreateDTO createDTO = MemoryCreateDTO.builder()
                    .description(TEST_DESCRIPTION)
                    .build();

            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class)))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.createMemory(createDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertEquals(TEST_DESCRIPTION, memoryResponse.getDescription());
            assertNull(memoryResponse.getMood());
            assertNull(memoryResponse.getFeelings());
            assertNull(memoryResponse.getLatitude());
            assertNull(memoryResponse.getLongitude());
            assertNull(memoryResponse.getLocationName());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class));
        }

        @Test
        @DisplayName("Create memory with invalid mood should propagate exception")
        void createMemory_InvalidMood_ThrowsException() {
            // Given
            MemoryCreateDTO createDTO = MemoryCreateDTO.builder()
                    .description(TEST_DESCRIPTION)
                    .mood("INVALID_MOOD")
                    .build();

            when(memoryService.createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class)))
                    .thenThrow(new IllegalArgumentException("Invalid mood value: INVALID_MOOD"));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> memoryController.createMemory(createDTO)
            );
            
            assertEquals("Invalid mood value: INVALID_MOOD", exception.getMessage());
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class));
        }
    }

    @Nested
    @DisplayName("Get Memory Endpoint Tests")
    class GetMemoryTests {

        @Test
        @DisplayName("Get memory with valid ID should return success response")
        void getMemory_ValidId_ReturnsSuccessResponse() {
            // Given
            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .mood(TEST_MOOD)
                    .feelings(TEST_FEELINGS)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.getMemory(TEST_USER_ID, TEST_MEMORY_ID))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.getMemory(TEST_MEMORY_ID);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Memory retrieved successfully", successResponse.getMessage());
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertEquals(TEST_MEMORY_ID, memoryResponse.getId());
            assertEquals(TEST_DESCRIPTION, memoryResponse.getDescription());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).getMemory(TEST_USER_ID, TEST_MEMORY_ID);
        }

        @Test
        @DisplayName("Get memory with non-existent ID should propagate exception")
        void getMemory_NonExistentId_ThrowsException() {
            // Given
            when(memoryService.getMemory(TEST_USER_ID, TEST_MEMORY_ID))
                    .thenThrow(new MemoryNotFoundException(TEST_MEMORY_ID, TEST_USER_ID));

            // When & Then
            MemoryNotFoundException exception = assertThrows(
                    MemoryNotFoundException.class,
                    () -> memoryController.getMemory(TEST_MEMORY_ID)
            );
            
            assertTrue(exception.getMessage().contains(TEST_MEMORY_ID.toString()));
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).getMemory(TEST_USER_ID, TEST_MEMORY_ID);
        }

        @Test
        @DisplayName("Get memory belonging to another user should propagate exception")
        void getMemory_AnotherUsersMemory_ThrowsException() {
            // Given
            when(memoryService.getMemory(TEST_USER_ID, TEST_MEMORY_ID))
                    .thenThrow(new MemoryAccessDeniedException(TEST_MEMORY_ID, TEST_USER_ID));

            // When & Then
            MemoryAccessDeniedException exception = assertThrows(
                    MemoryAccessDeniedException.class,
                    () -> memoryController.getMemory(TEST_MEMORY_ID)
            );
            
            assertTrue(exception.getMessage().contains(TEST_MEMORY_ID.toString()));
            assertTrue(exception.getMessage().contains(TEST_USER_ID.toString()));
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).getMemory(TEST_USER_ID, TEST_MEMORY_ID);
        }
    }

    @Nested
    @DisplayName("Get User Memories Endpoint Tests")
    class GetUserMemoriesTests {

        @Test
        @DisplayName("Get user memories with default pagination should return success response")
        void getUserMemories_DefaultPagination_ReturnsSuccessResponse() {
            // Given
            MemoryResponseDTO memory1 = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description("Memory 1")
                    .createdAt(LocalDateTime.now())
                    .build();

            MemoryResponseDTO memory2 = MemoryResponseDTO.builder()
                    .id(UUID.randomUUID())
                    .description("Memory 2")
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .build();

            Page<MemoryResponseDTO> memoryPage = new PageImpl<>(
                    List.of(memory1, memory2),
                    PageRequest.of(0, 20),
                    2
            );

            when(memoryService.getUserMemories(eq(TEST_USER_ID), any(Pageable.class)))
                    .thenReturn(memoryPage);

            // When
            ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> response = 
                    memoryController.getUserMemories(0, 20, "DESC", "createdAt");

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Page<MemoryResponseDTO>> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Memories retrieved successfully", successResponse.getMessage());
            
            Page<MemoryResponseDTO> responsePage = successResponse.getData();
            assertNotNull(responsePage);
            assertEquals(2, responsePage.getTotalElements());
            assertEquals(1, responsePage.getTotalPages());
            assertEquals(2, responsePage.getContent().size());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).getUserMemories(eq(TEST_USER_ID), any(Pageable.class));
        }

        @Test
        @DisplayName("Get user memories with custom pagination should return success response")
        void getUserMemories_CustomPagination_ReturnsSuccessResponse() {
            // Given
            Page<MemoryResponseDTO> emptyPage = new PageImpl<>(
                    List.of(),
                    PageRequest.of(2, 5),
                    0
            );

            when(memoryService.getUserMemories(eq(TEST_USER_ID), any(Pageable.class)))
                    .thenReturn(emptyPage);

            // When
            ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> response = 
                    memoryController.getUserMemories(2, 5, "ASC", "memoryDate");

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Page<MemoryResponseDTO>> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            Page<MemoryResponseDTO> responsePage = successResponse.getData();
            assertNotNull(responsePage);
            assertEquals(0, responsePage.getTotalElements());
            assertTrue(responsePage.getContent().isEmpty());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).getUserMemories(eq(TEST_USER_ID), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("Update Memory Endpoint Tests")
    class UpdateMemoryTests {

        @Test
        @DisplayName("Update memory with valid data should return success response")
        void updateMemory_ValidData_ReturnsSuccessResponse() {
            // Given
            MemoryUpdateDTO updateDTO = MemoryUpdateDTO.builder()
                    .description("Updated description")
                    .mood("SAD")
                    .feelings("Feeling down today")
                    .build();

            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description("Updated description")
                    .mood("SAD")
                    .feelings("Feeling down today")
                    .createdAt(LocalDateTime.now().minusDays(1)) // Original creation time preserved
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.updateMemory(TEST_USER_ID, TEST_MEMORY_ID, updateDTO))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.updateMemory(TEST_MEMORY_ID, updateDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Memory updated successfully", successResponse.getMessage());
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertEquals(TEST_MEMORY_ID, memoryResponse.getId());
            assertEquals("Updated description", memoryResponse.getDescription());
            assertEquals("SAD", memoryResponse.getMood());
            assertEquals("Feeling down today", memoryResponse.getFeelings());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).updateMemory(TEST_USER_ID, TEST_MEMORY_ID, updateDTO);
        }

        @Test
        @DisplayName("Update memory with partial data should return success response")
        void updateMemory_PartialData_ReturnsSuccessResponse() {
            // Given
            MemoryUpdateDTO updateDTO = MemoryUpdateDTO.builder()
                    .description("Only description updated")
                    .build();

            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description("Only description updated")
                    .mood(TEST_MOOD) // Original mood preserved
                    .feelings(TEST_FEELINGS) // Original feelings preserved
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.updateMemory(TEST_USER_ID, TEST_MEMORY_ID, updateDTO))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.updateMemory(TEST_MEMORY_ID, updateDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertEquals("Only description updated", memoryResponse.getDescription());
            assertEquals(TEST_MOOD, memoryResponse.getMood()); // Original preserved
            assertEquals(TEST_FEELINGS, memoryResponse.getFeelings()); // Original preserved

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).updateMemory(TEST_USER_ID, TEST_MEMORY_ID, updateDTO);
        }

        @Test
        @DisplayName("Update non-existent memory should propagate exception")
        void updateMemory_NonExistentMemory_ThrowsException() {
            // Given
            MemoryUpdateDTO updateDTO = MemoryUpdateDTO.builder()
                    .description("Updated description")
                    .build();

            when(memoryService.updateMemory(TEST_USER_ID, TEST_MEMORY_ID, updateDTO))
                    .thenThrow(new MemoryNotFoundException(TEST_MEMORY_ID, TEST_USER_ID));

            // When & Then
            MemoryNotFoundException exception = assertThrows(
                    MemoryNotFoundException.class,
                    () -> memoryController.updateMemory(TEST_MEMORY_ID, updateDTO)
            );
            
            assertTrue(exception.getMessage().contains(TEST_MEMORY_ID.toString()));
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).updateMemory(TEST_USER_ID, TEST_MEMORY_ID, updateDTO);
        }
    }

    @Nested
    @DisplayName("Delete Memory Endpoint Tests")
    class DeleteMemoryTests {

        @Test
        @DisplayName("Delete memory with valid ID should return success response")
        void deleteMemory_ValidId_ReturnsSuccessResponse() {
            // Given
            doNothing().when(memoryService).deleteMemory(TEST_USER_ID, TEST_MEMORY_ID);

            // When
            ResponseEntity<SuccessResponse<Void>> response = 
                    memoryController.deleteMemory(TEST_MEMORY_ID);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Void> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Memory deleted successfully", successResponse.getMessage());
            assertNull(successResponse.getData());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).deleteMemory(TEST_USER_ID, TEST_MEMORY_ID);
        }

        @Test
        @DisplayName("Delete non-existent memory should propagate exception")
        void deleteMemory_NonExistentMemory_ThrowsException() {
            // Given
            doThrow(new MemoryNotFoundException(TEST_MEMORY_ID, TEST_USER_ID))
                    .when(memoryService).deleteMemory(TEST_USER_ID, TEST_MEMORY_ID);

            // When & Then
            MemoryNotFoundException exception = assertThrows(
                    MemoryNotFoundException.class,
                    () -> memoryController.deleteMemory(TEST_MEMORY_ID)
            );
            
            assertTrue(exception.getMessage().contains(TEST_MEMORY_ID.toString()));
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).deleteMemory(TEST_USER_ID, TEST_MEMORY_ID);
        }

        @Test
        @DisplayName("Delete another user's memory should propagate exception")
        void deleteMemory_AnotherUsersMemory_ThrowsException() {
            // Given
            doThrow(new MemoryAccessDeniedException(TEST_MEMORY_ID, TEST_USER_ID))
                    .when(memoryService).deleteMemory(TEST_USER_ID, TEST_MEMORY_ID);

            // When & Then
            MemoryAccessDeniedException exception = assertThrows(
                    MemoryAccessDeniedException.class,
                    () -> memoryController.deleteMemory(TEST_MEMORY_ID)
            );
            
            assertTrue(exception.getMessage().contains(TEST_MEMORY_ID.toString()));
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).deleteMemory(TEST_USER_ID, TEST_MEMORY_ID);
        }
    }

    @Nested
    @DisplayName("Record Mood Endpoint Tests")
    class RecordMoodTests {

        @Test
        @DisplayName("Record mood with valid data should return success response")
        void recordMood_ValidData_ReturnsSuccessResponse() {
            // Given
            MoodDTO moodDTO = MoodDTO.builder()
                    .mood("EXCITED")
                    .feelings("Very excited about the trip!")
                    .build();

            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .mood("EXCITED")
                    .feelings("Very excited about the trip!")
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.recordMood(TEST_MEMORY_ID, moodDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Mood recorded successfully", successResponse.getMessage());
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertEquals(TEST_MEMORY_ID, memoryResponse.getId());
            assertEquals("EXCITED", memoryResponse.getMood());
            assertEquals("Very excited about the trip!", memoryResponse.getFeelings());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO);
        }

        @Test
        @DisplayName("Record mood with invalid mood value should propagate exception")
        void recordMood_InvalidMood_ThrowsException() {
            // Given
            MoodDTO moodDTO = MoodDTO.builder()
                    .mood("INVALID_MOOD")
                    .build();

            when(memoryService.recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO))
                    .thenThrow(new IllegalArgumentException("Invalid mood value: INVALID_MOOD"));

            // When & Then
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> memoryController.recordMood(TEST_MEMORY_ID, moodDTO)
            );
            
            assertEquals("Invalid mood value: INVALID_MOOD", exception.getMessage());
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO);
        }

        @Test
        @DisplayName("Record mood for non-existent memory should propagate exception")
        void recordMood_NonExistentMemory_ThrowsException() {
            // Given
            MoodDTO moodDTO = MoodDTO.builder()
                    .mood("HAPPY")
                    .build();

            when(memoryService.recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO))
                    .thenThrow(new MemoryNotFoundException(TEST_MEMORY_ID, TEST_USER_ID));

            // When & Then
            MemoryNotFoundException exception = assertThrows(
                    MemoryNotFoundException.class,
                    () -> memoryController.recordMood(TEST_MEMORY_ID, moodDTO)
            );
            
            assertTrue(exception.getMessage().contains(TEST_MEMORY_ID.toString()));
            verify(securityUtil).getCurrentUserId();
            verify(memoryService).recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO);
        }
    }

    @Nested
    @DisplayName("Search Endpoint Tests")
    class SearchTests {

        @Test
        @DisplayName("Search by date range with valid dates should return success response")
        void searchByDateRange_ValidDates_ReturnsSuccessResponse() {
            // Given
            MemoryResponseDTO memory = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .memoryDate(TEST_MEMORY_DATE)
                    .createdAt(LocalDateTime.now())
                    .build();

            Page<MemoryResponseDTO> memoryPage = new PageImpl<>(
                    List.of(memory),
                    PageRequest.of(0, 20),
                    1
            );

            when(memoryService.searchByDateRange(eq(TEST_USER_ID), eq(TEST_START_DATE), eq(TEST_END_DATE), any(Pageable.class)))
                    .thenReturn(memoryPage);

            // When
            ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> response = 
                    memoryController.searchByDateRange(TEST_START_DATE, TEST_END_DATE, 0, 20);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Page<MemoryResponseDTO>> successResponse = response.getBody();
            assertNotNull(successResponse);
            assertEquals(200, successResponse.getStatus());
            assertEquals("Search completed successfully", successResponse.getMessage());
            
            Page<MemoryResponseDTO> responsePage = successResponse.getData();
            assertNotNull(responsePage);
            assertEquals(1, responsePage.getTotalElements());
            assertEquals(1, responsePage.getContent().size());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).searchByDateRange(eq(TEST_USER_ID), eq(TEST_START_DATE), eq(TEST_END_DATE), any(Pageable.class));
        }

        @Test
        @DisplayName("Search by mood with valid mood should return success response")
        void searchByMood_ValidMood_ReturnsSuccessResponse() {
            // Given
            Page<MemoryResponseDTO> emptyPage = new PageImpl<>(
                    List.of(),
                    PageRequest.of(0, 20),
                    0
            );

            when(memoryService.searchByMood(eq(TEST_USER_ID), eq("HAPPY"), any(Pageable.class)))
                    .thenReturn(emptyPage);

            // When
            ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> response = 
                    memoryController.searchByMood("HAPPY", 0, 20);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Page<MemoryResponseDTO>> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            Page<MemoryResponseDTO> responsePage = successResponse.getData();
            assertNotNull(responsePage);
            assertEquals(0, responsePage.getTotalElements());
            assertTrue(responsePage.getContent().isEmpty());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).searchByMood(eq(TEST_USER_ID), eq("HAPPY"), any(Pageable.class));
        }

        @Test
        @DisplayName("Search by location with valid location should return success response")
        void searchByLocation_ValidLocation_ReturnsSuccessResponse() {
            // Given
            MemoryResponseDTO memory = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .locationName("New York")
                    .createdAt(LocalDateTime.now())
                    .build();

            Page<MemoryResponseDTO> memoryPage = new PageImpl<>(
                    List.of(memory),
                    PageRequest.of(0, 20),
                    1
            );

            when(memoryService.searchByLocation(eq(TEST_USER_ID), eq("New York"), any(Pageable.class)))
                    .thenReturn(memoryPage);

            // When
            ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> response = 
                    memoryController.searchByLocation("New York", 0, 20);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Page<MemoryResponseDTO>> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            Page<MemoryResponseDTO> responsePage = successResponse.getData();
            assertNotNull(responsePage);
            assertEquals(1, responsePage.getTotalElements());
            assertEquals("New York", responsePage.getContent().get(0).getLocationName());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).searchByLocation(eq(TEST_USER_ID), eq("New York"), any(Pageable.class));
        }

        @Test
        @DisplayName("Search by description with valid text should return success response")
        void searchByDescription_ValidText_ReturnsSuccessResponse() {
            // Given
            MemoryResponseDTO memory = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description("A wonderful day at the beach with friends")
                    .createdAt(LocalDateTime.now())
                    .build();

            Page<MemoryResponseDTO> memoryPage = new PageImpl<>(
                    List.of(memory),
                    PageRequest.of(0, 20),
                    1
            );

            when(memoryService.searchByDescription(eq(TEST_USER_ID), eq("beach"), any(Pageable.class)))
                    .thenReturn(memoryPage);

            // When
            ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> response = 
                    memoryController.searchByDescription("beach", 0, 20);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Page<MemoryResponseDTO>> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            Page<MemoryResponseDTO> responsePage = successResponse.getData();
            assertNotNull(responsePage);
            assertEquals(1, responsePage.getTotalElements());
            assertTrue(responsePage.getContent().get(0).getDescription().contains("beach"));

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).searchByDescription(eq(TEST_USER_ID), eq("beach"), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Create memory with null optional fields should still succeed")
        void createMemory_NullOptionalFields_ReturnsSuccessResponse() {
            // Given
            MemoryCreateDTO createDTO = MemoryCreateDTO.builder()
                    .description(TEST_DESCRIPTION)
                    .mood(null)
                    .feelings(null)
                    .latitude(null)
                    .longitude(null)
                    .locationName(null)
                    .memoryDate(null)
                    .tagNames(null)
                    .peopleNames(null)
                    .build();

            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class)))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.createMemory(createDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertNull(memoryResponse.getMood());
            assertNull(memoryResponse.getFeelings());
            assertNull(memoryResponse.getLatitude());
            assertNull(memoryResponse.getLongitude());
            assertNull(memoryResponse.getLocationName());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).createMemory(eq(TEST_USER_ID), any(MemoryCreateDTO.class));
        }

        @Test
        @DisplayName("Record mood with null feelings should still succeed")
        void recordMood_NullFeelings_ReturnsSuccessResponse() {
            // Given
            MoodDTO moodDTO = MoodDTO.builder()
                    .mood("NEUTRAL")
                    .feelings(null)
                    .build();

            MemoryResponseDTO responseDTO = MemoryResponseDTO.builder()
                    .id(TEST_MEMORY_ID)
                    .description(TEST_DESCRIPTION)
                    .mood("NEUTRAL")
                    .feelings(null)
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .updatedAt(LocalDateTime.now())
                    .build();

            when(memoryService.recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO))
                    .thenReturn(responseDTO);

            // When
            ResponseEntity<SuccessResponse<MemoryResponseDTO>> response = 
                    memoryController.recordMood(TEST_MEMORY_ID, moodDTO);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<MemoryResponseDTO> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            MemoryResponseDTO memoryResponse = successResponse.getData();
            assertNotNull(memoryResponse);
            assertEquals("NEUTRAL", memoryResponse.getMood());
            assertNull(memoryResponse.getFeelings());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).recordMood(TEST_USER_ID, TEST_MEMORY_ID, moodDTO);
        }

        @Test
        @DisplayName("Search with empty search text should return empty results")
        void searchByDescription_EmptyText_ReturnsEmptyResults() {
            // Given
            Page<MemoryResponseDTO> emptyPage = new PageImpl<>(
                    List.of(),
                    PageRequest.of(0, 20),
                    0
            );

            when(memoryService.searchByDescription(eq(TEST_USER_ID), eq(""), any(Pageable.class)))
                    .thenReturn(emptyPage);

            // When
            ResponseEntity<SuccessResponse<Page<MemoryResponseDTO>>> response = 
                    memoryController.searchByDescription("", 0, 20);

            // Then
            assertNotNull(response);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            
            SuccessResponse<Page<MemoryResponseDTO>> successResponse = response.getBody();
            assertNotNull(successResponse);
            
            Page<MemoryResponseDTO> responsePage = successResponse.getData();
            assertNotNull(responsePage);
            assertEquals(0, responsePage.getTotalElements());

            verify(securityUtil).getCurrentUserId();
            verify(memoryService).searchByDescription(eq(TEST_USER_ID), eq(""), any(Pageable.class));
        }
    }
}