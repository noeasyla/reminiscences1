package com.memoryjournal.memoryservice.property;

import com.memoryjournal.memoryservice.exception.InvalidMoodException;
import com.memoryjournal.memoryservice.util.MoodValidator;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.junit.jupiter.api.Tag;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property tests for mood validation.
 * 
 * Validates: Requirements 4.1
 * Property 6: Mood Validation
 * 
 * For any mood string input, the system shall correctly validate whether it matches 
 * the standardized set of allowed mood values (happy, sad, neutral, excited, etc.).
 */
@Tag("property")
@Tag("Feature: memory-journal-system")
@Tag("Property 6: Mood Validation")
public class MoodValidationPropertyTests {

    private final MoodValidator moodValidator = new MoodValidator();
    
    /**
     * Property 6.1: Valid mood acceptance
     * 
     * For any valid standardized mood value (HAPPY, SAD, NEUTRAL, EXCITED, etc.), 
     * the MoodValidator should accept it.
     * Validates Requirement 4.1: "WHERE mood recording is enabled, THE Memory_Service 
     * SHALL accept standardized mood values (e.g., happy, sad, neutral, excited)"
     */
    @Property(tries = 100)
    void validMoodAcceptanceProperty(
            @ForAll("validMoodValues") String validMood) {
        
        // Given: A valid mood value
        // When: Validate the mood
        boolean isValid = moodValidator.isValidMood(validMood);
        
        // Then: Mood should be valid
        assertTrue(isValid, "Valid mood should be accepted: " + validMood);
        
        // And: validateMood() should not throw exception
        assertDoesNotThrow(() -> moodValidator.validateMood(validMood),
            "Valid mood should not throw exception: " + validMood);
        
        // And: Normalized mood should be uppercase
        String normalized = moodValidator.normalizeMood(validMood);
        assertNotNull(normalized);
        assertEquals(normalized.toUpperCase(), normalized,
            "Normalized mood should be uppercase: " + normalized);
    }
    
    /**
     * Property 6.2: Invalid mood rejection
     * 
     * For any invalid mood value (not in the standardized list), 
     * the MoodValidator should reject it with appropriate exception.
     */
    @Property(tries = 100)
    void invalidMoodRejectionProperty(
            @ForAll("invalidMoodValues") String invalidMood) {
        
        // Given: An invalid mood value
        // When: Validate the mood
        boolean isValid = moodValidator.isValidMood(invalidMood);
        
        // Then: Mood should be invalid
        assertFalse(isValid, "Invalid mood should be rejected: " + invalidMood);
        
        // And: validateMood() should throw InvalidMoodException for non-null/empty values
        if (invalidMood != null && !invalidMood.trim().isEmpty()) {
            InvalidMoodException exception = assertThrows(InvalidMoodException.class,
                () -> moodValidator.validateMood(invalidMood),
                "Invalid mood should throw InvalidMoodException: " + invalidMood);
            
            // Exception message should contain the invalid mood
            assertTrue(exception.getMessage().contains(invalidMood),
                "Exception message should contain invalid mood: " + invalidMood);
        }
    }
    
    /**
     * Property 6.3: Mood normalization (case-insensitive matching)
     * 
     * Mood values should be normalized to uppercase, and validation should be case-insensitive.
     */
    @Property(tries = 100)
    void moodNormalizationProperty(
            @ForAll("validMoodValues") String validMood,
            @ForAll("caseVariations") String caseVariation) {
        
        // Given: A valid mood value and a case variation
        String mixedCaseMood = applyCaseVariation(validMood, caseVariation);
        
        // When: Validate the mixed case mood
        boolean isValid = moodValidator.isValidMood(mixedCaseMood);
        
        // Then: Mixed case mood should be valid (case-insensitive)
        assertTrue(isValid, "Mixed case mood should be valid: " + mixedCaseMood);
        
        // And: Normalized mood should be uppercase
        String normalized = moodValidator.normalizeMood(mixedCaseMood);
        assertNotNull(normalized);
        assertEquals(validMood.toUpperCase(), normalized,
            "Normalized mood should match uppercase valid mood: " + normalized);
        
        // And: validateMood() should not throw exception
        assertDoesNotThrow(() -> moodValidator.validateMood(mixedCaseMood),
            "Mixed case mood should not throw exception: " + mixedCaseMood);
    }
    
    /**
     * Property 6.4: Null and empty mood handling
     * 
     * Null and empty mood values should be handled gracefully.
     */
    @Property(tries = 100)
    void nullAndEmptyMoodHandlingProperty(
            @ForAll("nullOrEmptyStrings") String nullOrEmptyMood) {
        
        // Given: A null or empty mood value
        // When: Validate the mood
        boolean isValid = moodValidator.isValidMood(nullOrEmptyMood);
        
        // Then: Null or empty mood should be invalid
        assertFalse(isValid, "Null or empty mood should be invalid: " + nullOrEmptyMood);
        
        // And: validateMood() should not throw exception for null/empty
        assertDoesNotThrow(() -> moodValidator.validateMood(nullOrEmptyMood),
            "Null or empty mood should not throw exception");
        
        // And: normalizeMood() should return null for null/empty
        String normalized = moodValidator.normalizeMood(nullOrEmptyMood);
        assertNull(normalized, "Normalized null/empty mood should be null");
    }
    
    /**
     * Property 6.5: Complete set of valid moods
     * 
     * The MoodValidator should provide access to the complete set of valid moods.
     */
    @Property(tries = 50)
    void completeValidMoodSetProperty() {
        
        // Given: MoodValidator
        // When: Get valid moods set
        Set<String> validMoods = moodValidator.getValidMoods();
        
        // Then: Set should not be null or empty
        assertNotNull(validMoods);
        assertFalse(validMoods.isEmpty(), "Valid moods set should not be empty");
        
        // And: Should contain standard moods
        assertTrue(validMoods.contains("HAPPY"), "Should contain HAPPY");
        assertTrue(validMoods.contains("SAD"), "Should contain SAD");
        assertTrue(validMoods.contains("NEUTRAL"), "Should contain NEUTRAL");
        assertTrue(validMoods.contains("EXCITED"), "Should contain EXCITED");
        
        // And: All moods in set should be valid
        for (String mood : validMoods) {
            assertTrue(moodValidator.isValidMood(mood),
                "All moods in validMoods set should be valid: " + mood);
        }
    }
    
    /**
     * Property 6.6: Mood validation consistency
     * 
     * For any string, isValidMood() and validateMood() should be consistent.
     */
    @Property(tries = 100)
    void moodValidationConsistencyProperty(
            @ForAll @StringLength(min = 1, max = 50) @AlphaChars String anyString) {
        
        // Given: Any string
        // When: Check if mood is valid
        boolean isValid = moodValidator.isValidMood(anyString);
        
        // Then: Consistency between isValidMood() and validateMood()
        if (isValid) {
            // If isValidMood returns true, validateMood should not throw
            assertDoesNotThrow(() -> moodValidator.validateMood(anyString),
                "If isValidMood returns true, validateMood should not throw: " + anyString);
        } else {
            // If isValidMood returns false and string is not null/empty, validateMood should throw
            if (anyString != null && !anyString.trim().isEmpty()) {
                assertThrows(InvalidMoodException.class,
                    () -> moodValidator.validateMood(anyString),
                    "If isValidMood returns false, validateMood should throw: " + anyString);
            }
        }
    }
    
    /**
     * Provides valid mood values from the standardized set.
     */
    @Provide
    Arbitrary<String> validMoodValues() {
        return Arbitraries.of(
            "HAPPY", "SAD", "NEUTRAL", "EXCITED", "ANGRY", "CALM",
            "NOSTALGIC", "PROUD", "GRATEFUL", "HOPEFUL", "ANXIOUS",
            "RELAXED", "ENERGETIC", "TIRED", "INSPIRED", "BORED",
            "CONTENT", "FRUSTRATED", "JOYFUL", "PEACEFUL", "STRESSED"
        );
    }
    
    /**
     * Provides invalid mood values (not in the standardized set).
     */
    @Provide
    Arbitrary<String> invalidMoodValues() {
        return Arbitraries.strings()
                .withChars("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()_+-=[]{};':\"|,.<>/? ")
                .ofMinLength(1)
                .ofMaxLength(50)
                .filter(mood -> !moodValidator.isValidMood(mood));
    }
    
    /**
     * Provides case variation patterns (lowercase, uppercase, mixed case).
     */
    @Provide
    Arbitrary<String> caseVariations() {
        return Arbitraries.of("lower", "upper", "mixed");
    }
    
    /**
     * Provides null or empty strings.
     */
    @Provide
    Arbitrary<String> nullOrEmptyStrings() {
        return Arbitraries.strings()
                .ofMinLength(0)
                .ofMaxLength(10)
                .injectNull(0.5)
                .map(str -> str == null ? null : (str.isEmpty() ? "" : null))
                .filter(str -> str == null || str.isEmpty());
    }
    
    /**
     * Applies case variation to a string.
     */
    private String applyCaseVariation(String input, String variation) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        
        switch (variation) {
            case "lower":
                return input.toLowerCase();
            case "upper":
                return input.toUpperCase();
            case "mixed":
                // Create mixed case: alternate between upper and lower
                StringBuilder mixed = new StringBuilder();
                for (int i = 0; i < input.length(); i++) {
                    char c = input.charAt(i);
                    if (i % 2 == 0) {
                        mixed.append(Character.toLowerCase(c));
                    } else {
                        mixed.append(Character.toUpperCase(c));
                    }
                }
                return mixed.toString();
            default:
                return input;
        }
    }
}