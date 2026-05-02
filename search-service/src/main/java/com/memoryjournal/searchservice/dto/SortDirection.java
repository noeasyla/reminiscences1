package com.memoryjournal.searchservice.dto;

/**
 * Enum representing sort direction for search results.
 */
public enum SortDirection {
    
    /**
     * Ascending order (oldest first for dates, A-Z for text).
     */
    ASC,
    
    /**
     * Descending order (newest first for dates, Z-A for text).
     */
    DESC;
    
    /**
     * Converts string to SortDirection enum.
     * @param direction the direction string (case-insensitive)
     * @return SortDirection enum, defaults to DESC if invalid
     */
    public static SortDirection fromString(String direction) {
        if (direction == null) {
            return DESC;
        }
        try {
            return SortDirection.valueOf(direction.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DESC;
        }
    }
    
    /**
     * Checks if this sort direction is ascending.
     * @return true if ASC, false otherwise
     */
    public boolean isAscending() {
        return this == ASC;
    }
    
    /**
     * Checks if this sort direction is descending.
     * @return true if DESC, false otherwise
     */
    public boolean isDescending() {
        return this == DESC;
    }
}