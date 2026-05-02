package com.memoryjournal.memoryservice.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MemoryTest {

    @Test
    void testMemoryCreation() {
        // Given
        UUID userId = UUID.randomUUID();
        LocalDateTime memoryDate = LocalDateTime.now();
        
        // When
        Memory memory = Memory.builder()
                .userId(userId)
                .description("A wonderful day at the beach")
                .mood("HAPPY")
                .feelings("Excited and joyful")
                .latitude(new BigDecimal("40.712776"))
                .longitude(new BigDecimal("-74.005974"))
                .locationName("New York City")
                .memoryDate(memoryDate)
                .build();
        
        // Then
        assertNotNull(memory);
        assertEquals(userId, memory.getUserId());
        assertEquals("A wonderful day at the beach", memory.getDescription());
        assertEquals("HAPPY", memory.getMood());
        assertEquals("Excited and joyful", memory.getFeelings());
        assertEquals(new BigDecimal("40.712776"), memory.getLatitude());
        assertEquals(new BigDecimal("-74.005974"), memory.getLongitude());
        assertEquals("New York City", memory.getLocationName());
        assertEquals(memoryDate, memory.getMemoryDate());
        assertFalse(memory.isDeleted());
        assertNotNull(memory.getMediaFiles());
        assertNotNull(memory.getTags());
        assertNotNull(memory.getPeople());
        assertTrue(memory.getMediaFiles().isEmpty());
        assertTrue(memory.getTags().isEmpty());
        assertTrue(memory.getPeople().isEmpty());
    }

    @Test
    void testAddAndRemoveMediaFile() {
        // Given
        Memory memory = Memory.builder()
                .userId(UUID.randomUUID())
                .description("Test memory")
                .memoryDate(LocalDateTime.now())
                .build();
        
        MediaFile mediaFile = MediaFile.builder()
                .userId(memory.getUserId())
                .fileName("photo.jpg")
                .filePath("/uploads/photo.jpg")
                .fileType("IMAGE")
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider("LOCAL")
                .storageKey("photo123")
                .uploadedAt(LocalDateTime.now())
                .build();
        
        // When
        memory.addMediaFile(mediaFile);
        
        // Then
        assertEquals(1, memory.getMediaFiles().size());
        assertTrue(memory.getMediaFiles().contains(mediaFile));
        assertEquals(memory, mediaFile.getMemory());
        
        // When removing
        memory.removeMediaFile(mediaFile);
        
        // Then
        assertEquals(0, memory.getMediaFiles().size());
        assertFalse(memory.getMediaFiles().contains(mediaFile));
        assertNull(mediaFile.getMemory());
    }

    @Test
    void testAddAndRemoveTag() {
        // Given
        Memory memory = Memory.builder()
                .userId(UUID.randomUUID())
                .description("Test memory")
                .memoryDate(LocalDateTime.now())
                .build();
        
        Tag tag = Tag.builder()
                .userId(memory.getUserId())
                .tagName("vacation")
                .tagType("category")
                .createdAt(LocalDateTime.now())
                .build();
        
        // When
        memory.addTag(tag);
        
        // Then
        assertEquals(1, memory.getTags().size());
        assertTrue(memory.getTags().contains(tag));
        assertEquals(1, tag.getMemories().size());
        assertTrue(tag.getMemories().contains(memory));
        
        // When removing
        memory.removeTag(tag);
        
        // Then
        assertEquals(0, memory.getTags().size());
        assertFalse(memory.getTags().contains(tag));
        assertEquals(0, tag.getMemories().size());
        assertFalse(tag.getMemories().contains(memory));
    }

    @Test
    void testAddAndRemovePerson() {
        // Given
        Memory memory = Memory.builder()
                .userId(UUID.randomUUID())
                .description("Test memory")
                .memoryDate(LocalDateTime.now())
                .build();
        
        Person person = Person.builder()
                .userId(memory.getUserId())
                .personName("John Doe")
                .relationship("friend")
                .createdAt(LocalDateTime.now())
                .build();
        
        // When
        memory.addPerson(person);
        
        // Then
        assertEquals(1, memory.getPeople().size());
        assertTrue(memory.getPeople().contains(person));
        assertEquals(1, person.getMemories().size());
        assertTrue(person.getMemories().contains(memory));
        
        // When removing
        memory.removePerson(person);
        
        // Then
        assertEquals(0, memory.getPeople().size());
        assertFalse(memory.getPeople().contains(person));
        assertEquals(0, person.getMemories().size());
        assertFalse(person.getMemories().contains(memory));
    }

    @Test
    void testSoftDeleteAndRestore() {
        // Given
        Memory memory = Memory.builder()
                .userId(UUID.randomUUID())
                .description("Test memory")
                .memoryDate(LocalDateTime.now())
                .build();
        
        // Initially not deleted
        assertFalse(memory.isDeleted());
        
        // When soft deleting
        memory.softDelete();
        
        // Then
        assertTrue(memory.isDeleted());
        
        // When restoring
        memory.restore();
        
        // Then
        assertFalse(memory.isDeleted());
    }

    @Test
    void testTagBelongsToUser() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        
        Tag tag = Tag.builder()
                .userId(userId)
                .tagName("test")
                .tagType("category")
                .build();
        
        // Then
        assertTrue(tag.belongsToUser(userId));
        assertFalse(tag.belongsToUser(otherUserId));
    }

    @Test
    void testPersonBelongsToUser() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        
        Person person = Person.builder()
                .userId(userId)
                .personName("test")
                .relationship("friend")
                .build();
        
        // Then
        assertTrue(person.belongsToUser(userId));
        assertFalse(person.belongsToUser(otherUserId));
    }

    @Test
    void testMediaFileBelongsToUser() {
        // Given
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        
        MediaFile mediaFile = MediaFile.builder()
                .userId(userId)
                .fileName("test.jpg")
                .filePath("/test.jpg")
                .fileType("IMAGE")
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider("LOCAL")
                .storageKey("test123")
                .uploadedAt(LocalDateTime.now())
                .build();
        
        // Then
        assertTrue(mediaFile.belongsToUser(userId));
        assertFalse(mediaFile.belongsToUser(otherUserId));
    }
}