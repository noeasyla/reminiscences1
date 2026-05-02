package com.memoryjournal.memoryservice.util;

import com.memoryjournal.memoryservice.exception.InvalidMoodException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
public class MoodValidator {
    
    // Standardized mood values as per Requirement 4.1
    private static final Set<String> VALID_MOODS = new HashSet<>(Arrays.asList(
        "HAPPY", "SAD", "NEUTRAL", "EXCITED", "ANGRY", "CALM", 
        "NOSTALGIC", "PROUD", "GRATEFUL", "HOPEFUL", "ANXIOUS",
        "RELAXED", "ENERGETIC", "TIRED", "INSPIRED", "BORED",
        "CONTENT", "FRUSTRATED", "JOYFUL", "PEACEFUL", "STRESSED"
    ));
    
    /**
     * Validates if a mood string is a valid standardized mood value.
     * 
     * @param mood the mood string to validate
     * @return true if the mood is valid, false otherwise
     */
    public boolean isValidMood(String mood) {
        if (mood == null || mood.trim().isEmpty()) {
            return false;
        }
        return VALID_MOODS.contains(mood.toUpperCase());
    }
    
    /**
     * Validates a mood string and throws an exception if invalid.
     * 
     * @param mood the mood string to validate
     * @throws InvalidMoodException if the mood is invalid
     */
    public void validateMood(String mood) {
        if (mood != null && !mood.trim().isEmpty() && !isValidMood(mood)) {
            throw new InvalidMoodException(mood);
        }
    }
    
    /**
     * Gets the set of valid mood values.
     * 
     * @return a set of valid mood strings
     */
    public Set<String> getValidMoods() {
        return new HashSet<>(VALID_MOODS);
    }
    
    /**
     * Normalizes a mood string to uppercase.
     * 
     * @param mood the mood string to normalize
     * @return the normalized mood string, or null if input is null/empty
     */
    public String normalizeMood(String mood) {
        if (mood == null || mood.trim().isEmpty()) {
            return null;
        }
        return mood.toUpperCase();
    }
}