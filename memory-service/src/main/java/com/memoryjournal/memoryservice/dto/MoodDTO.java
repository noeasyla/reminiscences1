package com.memoryjournal.memoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoodDTO {
    
    @NotBlank(message = "Mood is required")
    private String mood; // HAPPY, SAD, NEUTRAL, EXCITED, etc.
    
    private String feelings; // Optional free-text feelings description
}