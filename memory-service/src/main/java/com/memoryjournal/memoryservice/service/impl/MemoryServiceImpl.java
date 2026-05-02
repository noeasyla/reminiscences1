package com.memoryjournal.memoryservice.service.impl;

import com.memoryjournal.memoryservice.dto.*;
import com.memoryjournal.memoryservice.exception.MemoryAccessDeniedException;
import com.memoryjournal.memoryservice.exception.MemoryNotFoundException;
import com.memoryjournal.memoryservice.mapper.MemoryMapper;
import com.memoryjournal.memoryservice.model.Memory;
import com.memoryjournal.memoryservice.model.MediaFile;
import com.memoryjournal.memoryservice.model.Person;
import com.memoryjournal.memoryservice.model.Tag;
import com.memoryjournal.memoryservice.repository.MemoryRepository;
import com.memoryjournal.memoryservice.repository.PersonRepository;
import com.memoryjournal.memoryservice.repository.TagRepository;
import com.memoryjournal.memoryservice.service.MemoryService;
import com.memoryjournal.memoryservice.util.MoodValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemoryServiceImpl implements MemoryService {
    
    private final MemoryRepository memoryRepository;
    private final TagRepository tagRepository;
    private final PersonRepository personRepository;
    private final MoodValidator moodValidator;
    private final MemoryMapper memoryMapper;
    
    @Override
    @Transactional
    public MemoryResponseDTO createMemory(UUID userId, MemoryCreateDTO memoryCreateDTO) {
        log.info("Creating memory for user: {}", userId);
        
        // Validate mood if provided
        if (memoryCreateDTO.getMood() != null && !memoryCreateDTO.getMood().trim().isEmpty()) {
            moodValidator.validateMood(memoryCreateDTO.getMood());
        }
        
        // Build the memory entity
        Memory memory = Memory.builder()
                .userId(userId)
                .description(memoryCreateDTO.getDescription())
                .mood(memoryCreateDTO.getMood() != null ? 
                      moodValidator.normalizeMood(memoryCreateDTO.getMood()) : null)
                .feelings(memoryCreateDTO.getFeelings())
                .latitude(memoryCreateDTO.getLatitude())
                .longitude(memoryCreateDTO.getLongitude())
                .locationName(memoryCreateDTO.getLocationName())
                .memoryDate(memoryCreateDTO.getMemoryDate() != null ? 
                           memoryCreateDTO.getMemoryDate() : LocalDateTime.now())
                .isDeleted(false)
                .build();
        
        // Handle tags
        if (memoryCreateDTO.getTagNames() != null && !memoryCreateDTO.getTagNames().isEmpty()) {
            List<Tag> tags = findOrCreateTags(userId, memoryCreateDTO.getTagNames());
            memory.setTags(tags);
        }
        
        // Handle people
        if (memoryCreateDTO.getPeopleNames() != null && !memoryCreateDTO.getPeopleNames().isEmpty()) {
            List<Person> people = findOrCreatePeople(userId, memoryCreateDTO.getPeopleNames());
            memory.setPeople(people);
        }
        
        // Save the memory
        Memory savedMemory = memoryRepository.save(memory);
        log.info("Memory created with ID: {}", savedMemory.getId());
        
        return memoryMapper.toResponseDTO(savedMemory);
    }
    
    @Override
    @Transactional(readOnly = true)
    public MemoryResponseDTO getMemory(UUID userId, UUID memoryId) {
        log.info("Getting memory {} for user: {}", memoryId, userId);
        
        Memory memory = memoryRepository.findByIdAndUserIdAndIsDeletedFalse(memoryId, userId)
                .orElseThrow(() -> {
                    // Check if memory exists but belongs to another user
                    Optional<Memory> otherUserMemory = memoryRepository.findById(memoryId);
                    if (otherUserMemory.isPresent()) {
                        throw new MemoryAccessDeniedException(memoryId, userId);
                    }
                    throw new MemoryNotFoundException(memoryId, userId);
                });
        
        return memoryMapper.toResponseDTO(memory);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MemoryResponseDTO> getUserMemories(UUID userId, Pageable pageable) {
        log.info("Getting memories for user: {} with pagination: {}", userId, pageable);
        
        Page<Memory> memories = memoryRepository.findByUserIdAndIsDeletedFalse(userId, pageable);
        return memories.map(memoryMapper::toResponseDTO);
    }
    
    @Override
    @Transactional
    public MemoryResponseDTO updateMemory(UUID userId, UUID memoryId, MemoryUpdateDTO memoryUpdateDTO) {
        log.info("Updating memory {} for user: {}", memoryId, userId);
        
        // Get existing memory with authorization check
        Memory memory = memoryRepository.findByIdAndUserIdAndIsDeletedFalse(memoryId, userId)
                .orElseThrow(() -> new MemoryNotFoundException(memoryId, userId));
        
        // Update fields if provided (partial update)
        // Use mapper for non-mood fields
        if (memoryUpdateDTO.getDescription() != null) {
            memory.setDescription(memoryUpdateDTO.getDescription());
        }
        
        if (memoryUpdateDTO.getMood() != null) {
            moodValidator.validateMood(memoryUpdateDTO.getMood());
            memory.setMood(moodValidator.normalizeMood(memoryUpdateDTO.getMood()));
        }
        
        if (memoryUpdateDTO.getFeelings() != null) {
            memory.setFeelings(memoryUpdateDTO.getFeelings());
        }
        
        if (memoryUpdateDTO.getLatitude() != null) {
            memory.setLatitude(memoryUpdateDTO.getLatitude());
        }
        
        if (memoryUpdateDTO.getLongitude() != null) {
            memory.setLongitude(memoryUpdateDTO.getLongitude());
        }
        
        if (memoryUpdateDTO.getLocationName() != null) {
            memory.setLocationName(memoryUpdateDTO.getLocationName());
        }
        
        if (memoryUpdateDTO.getMemoryDate() != null) {
            memory.setMemoryDate(memoryUpdateDTO.getMemoryDate());
        }
        
        // Handle tags if provided
        if (memoryUpdateDTO.getTagNames() != null) {
            List<Tag> tags = findOrCreateTags(userId, memoryUpdateDTO.getTagNames());
            memory.setTags(tags);
        }
        
        // Handle people if provided
        if (memoryUpdateDTO.getPeopleNames() != null) {
            List<Person> people = findOrCreatePeople(userId, memoryUpdateDTO.getPeopleNames());
            memory.setPeople(people);
        }
        
        // Note: Creation timestamp is preserved automatically (Requirement 2.3)
        // The @UpdateTimestamp annotation will update the updatedAt field
        
        Memory updatedMemory = memoryRepository.save(memory);
        log.info("Memory {} updated successfully", memoryId);
        
        return memoryMapper.toResponseDTO(updatedMemory);
    }
    
    @Override
    @Transactional
    public void deleteMemory(UUID userId, UUID memoryId) {
        log.info("Soft deleting memory {} for user: {}", memoryId, userId);
        
        Memory memory = memoryRepository.findByIdAndUserIdAndIsDeletedFalse(memoryId, userId)
                .orElseThrow(() -> new MemoryNotFoundException(memoryId, userId));
        
        memory.softDelete();
        memoryRepository.save(memory);
        
        log.info("Memory {} soft deleted successfully", memoryId);
    }
    
    @Override
    @Transactional
    public MemoryResponseDTO recordMood(UUID userId, UUID memoryId, MoodDTO moodDTO) {
        log.info("Recording mood for memory {} for user: {}", memoryId, userId);
        
        // Validate mood
        moodValidator.validateMood(moodDTO.getMood());
        
        // Get existing memory with authorization check
        Memory memory = memoryRepository.findByIdAndUserIdAndIsDeletedFalse(memoryId, userId)
                .orElseThrow(() -> new MemoryNotFoundException(memoryId, userId));
        
        // Update mood and feelings
        memory.setMood(moodValidator.normalizeMood(moodDTO.getMood()));
        if (moodDTO.getFeelings() != null) {
            memory.setFeelings(moodDTO.getFeelings());
        }
        
        Memory updatedMemory = memoryRepository.save(memory);
        log.info("Mood recorded for memory {}", memoryId);
        
        return memoryMapper.toResponseDTO(updatedMemory);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MemoryResponseDTO> searchByDateRange(UUID userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.info("Searching memories by date range for user: {} from {} to {}", userId, startDate, endDate);
        
        Page<Memory> memories = memoryRepository.findByUserIdAndMemoryDateBetween(
                userId, startDate, endDate, pageable);
        return memories.map(memoryMapper::toResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MemoryResponseDTO> searchByMood(UUID userId, String mood, Pageable pageable) {
        log.info("Searching memories by mood for user: {} with mood: {}", userId, mood);
        
        // Validate and normalize mood
        moodValidator.validateMood(mood);
        String normalizedMood = moodValidator.normalizeMood(mood);
        
        Page<Memory> memories = memoryRepository.findByUserIdAndMood(userId, normalizedMood, pageable);
        return memories.map(memoryMapper::toResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MemoryResponseDTO> searchByLocation(UUID userId, String locationName, Pageable pageable) {
        log.info("Searching memories by location for user: {} with location: {}", userId, locationName);
        
        Page<Memory> memories = memoryRepository.findByUserIdAndLocationNameContainingIgnoreCase(
                userId, locationName, pageable);
        return memories.map(memoryMapper::toResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MemoryResponseDTO> searchByDescription(UUID userId, String searchText, Pageable pageable) {
        log.info("Searching memories by description for user: {} with text: {}", userId, searchText);
        
        Page<Memory> memories = memoryRepository.searchByDescription(userId, searchText, pageable);
        return memories.map(memoryMapper::toResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MemoryResponseDTO> searchByTag(UUID userId, UUID tagId, Pageable pageable) {
        log.info("Searching memories by tag for user: {} with tag ID: {}", userId, tagId);
        
        Page<Memory> memories = memoryRepository.findByUserIdAndTagId(userId, tagId, pageable);
        return memories.map(memoryMapper::toResponseDTO);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MemoryResponseDTO> searchByPerson(UUID userId, UUID personId, Pageable pageable) {
        log.info("Searching memories by person for user: {} with person ID: {}", userId, personId);
        
        Page<Memory> memories = memoryRepository.findByUserIdAndPersonId(userId, personId, pageable);
        return memories.map(memoryMapper::toResponseDTO);
    }
    
    // Helper methods
    
    private List<Tag> findOrCreateTags(UUID userId, List<String> tagNames) {
        List<Tag> tags = new ArrayList<>();
        
        for (String tagName : tagNames) {
            if (tagName == null || tagName.trim().isEmpty()) {
                continue;
            }
            
            // Try to find existing tag for this user
            Optional<Tag> existingTag = tagRepository.findByUserIdAndTagName(userId, tagName.trim());
            
            if (existingTag.isPresent()) {
                tags.add(existingTag.get());
            } else {
                // Create new tag
                Tag newTag = Tag.builder()
                        .userId(userId)
                        .tagName(tagName.trim())
                        .tagType("USER_DEFINED") // Default type
                        .build();
                tags.add(tagRepository.save(newTag));
            }
        }
        
        return tags;
    }
    
    private List<Person> findOrCreatePeople(UUID userId, List<String> peopleNames) {
        List<Person> people = new ArrayList<>();
        
        for (String personName : peopleNames) {
            if (personName == null || personName.trim().isEmpty()) {
                continue;
            }
            
            // Try to find existing person for this user
            Optional<Person> existingPerson = personRepository.findByUserIdAndPersonName(userId, personName.trim());
            
            if (existingPerson.isPresent()) {
                people.add(existingPerson.get());
            } else {
                // Create new person
                Person newPerson = Person.builder()
                        .userId(userId)
                        .personName(personName.trim())
                        .relationship("UNSPECIFIED") // Default relationship
                        .build();
                people.add(personRepository.save(newPerson));
            }
        }
        
        return people;
    }
    
}