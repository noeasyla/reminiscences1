package com.memoryjournal.memoryservice.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    @Test
    void testPersonCreation() {
        // Given
        UUID userId = UUID.randomUUID();
        
        // When
        Person person = Person.builder()
                .userId(userId)
                .personName("John Doe")
                .relationship("friend")
                .createdAt(LocalDateTime.now())
                .build();
        
        // Then
        assertNotNull(person);
        assertEquals(userId, person.getUserId());
        assertEquals("John Doe", person.getPersonName());
        assertEquals("friend", person.getRelationship());
        assertNotNull(person.getCreatedAt());
        assertNotNull(person.getMemories());
        assertTrue(person.getMemories().isEmpty());
    }

    @Test
    void testStaticCreateMethod() {
        // Given
        UUID userId = UUID.randomUUID();
        
        // When
        Person person = Person.create(userId, "Jane Smith", "family");
        
        // Then
        assertNotNull(person);
        assertEquals(userId, person.getUserId());
        assertEquals("Jane Smith", person.getPersonName());
        assertEquals("family", person.getRelationship());
        assertNull(person.getCreatedAt()); // createdAt will be set by JPA
    }

    @Test
    void testBelongsToUser() {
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
}