package com.memoryjournal.memoryservice.repository;

import com.memoryjournal.memoryservice.model.Memory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class MemoryRepositoryTest {

    @Autowired
    private MemoryRepository memoryRepository;

    @Test
    void testSaveAndFindMemory() {
        // Given
        UUID userId = UUID.randomUUID();
        LocalDateTime memoryDate = LocalDateTime.now();
        
        Memory memory = Memory.builder()
                .userId(userId)
                .description("Test memory")
                .mood("HAPPY")
                .feelings("Excited")
                .latitude(new BigDecimal("40.712776"))
                .longitude(new BigDecimal("-74.005974"))
                .locationName("New York")
                .memoryDate(memoryDate)
                .build();
        
        // When
        Memory savedMemory = memoryRepository.save(memory);
        
        // Then
        assertNotNull(savedMemory);
        assertNotNull(savedMemory.getId());
        assertEquals(userId, savedMemory.getUserId());
        assertEquals("Test memory", savedMemory.getDescription());
        assertEquals("HAPPY", savedMemory.getMood());
        assertEquals("Excited", savedMemory.getFeelings());
        assertEquals(new BigDecimal("40.712776"), savedMemory.getLatitude());
        assertEquals(new BigDecimal("-74.005974"), savedMemory.getLongitude());
        assertEquals("New York", savedMemory.getLocationName());
        assertEquals(memoryDate, savedMemory.getMemoryDate());
        assertFalse(savedMemory.isDeleted());
        assertNotNull(savedMemory.getCreatedAt());
        assertNotNull(savedMemory.getUpdatedAt());
        
        // When finding by ID and user ID
        Optional<Memory> foundMemory = memoryRepository.findByIdAndUserId(savedMemory.getId(), userId);
        
        // Then
        assertTrue(foundMemory.isPresent());
        assertEquals(savedMemory.getId(), foundMemory.get().getId());
        assertEquals(userId, foundMemory.get().getUserId());
    }

    @Test
    void testFindByIdAndUserIdNotFound() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        UUID memoryId = UUID.randomUUID();
        
        // When
        Optional<Memory> foundMemory = memoryRepository.findByIdAndUserId(memoryId, userId);
        
        // Then
        assertFalse(foundMemory.isPresent());
    }

    @Test
    void testCountByUserId() {
        // Given
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        
        Memory memory1 = Memory.builder()
                .userId(userId1)
                .description("Memory 1")
                .memoryDate(LocalDateTime.now())
                .build();
        
        Memory memory2 = Memory.builder()
                .userId(userId1)
                .description("Memory 2")
                .memoryDate(LocalDateTime.now())
                .build();
        
        Memory memory3 = Memory.builder()
                .userId(userId2)
                .description("Memory 3")
                .memoryDate(LocalDateTime.now())
                .build();
        
        memoryRepository.save(memory1);
        memoryRepository.save(memory2);
        memoryRepository.save(memory3);
        
        // When
        long countUser1 = memoryRepository.countByUserId(userId1);
        long countUser2 = memoryRepository.countByUserId(userId2);
        
        // Then
        assertEquals(2, countUser1);
        assertEquals(1, countUser2);
    }
}