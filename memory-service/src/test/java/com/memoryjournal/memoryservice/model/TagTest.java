package com.memoryjournal.memoryservice.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TagTest {

    @Test
    void testTagCreation() {
        // Given
        UUID userId = UUID.randomUUID();
        
        // When
        Tag tag = Tag.builder()
                .userId(userId)
                .tagName("vacation")
                .tagType("category")
                .createdAt(LocalDateTime.now())
                .build();
        
        // Then
        assertNotNull(tag);
        assertEquals(userId, tag.getUserId());
        assertEquals("vacation", tag.getTagName());
        assertEquals("category", tag.getTagType());
        assertNotNull(tag.getCreatedAt());
        assertNotNull(tag.getMemories());
        assertTrue(tag.getMemories().isEmpty());
    }

    @Test
    void testStaticCreateMethod() {
        // Given
        UUID userId = UUID.randomUUID();
        
        // When
        Tag tag = Tag.create(userId, "birthday", "event");
        
        // Then
        assertNotNull(tag);
        assertEquals(userId, tag.getUserId());
        assertEquals("birthday", tag.getTagName());
        assertEquals("event", tag.getTagType());
        assertNull(tag.getCreatedAt()); // createdAt will be set by JPA
    }

    @Test
    void testBelongsToUser() {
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
}