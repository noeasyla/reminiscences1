package com.memoryjournal.memoryservice.mapper;

import com.memoryjournal.memoryservice.dto.*;
import com.memoryjournal.memoryservice.model.MediaFile;
import com.memoryjournal.memoryservice.model.Memory;
import com.memoryjournal.memoryservice.model.Person;
import com.memoryjournal.memoryservice.model.Tag;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class MemoryMapper {
    
    /**
     * Converts a Memory entity to a MemoryResponseDTO.
     * 
     * @param memory the Memory entity
     * @return the MemoryResponseDTO
     */
    public MemoryResponseDTO toResponseDTO(Memory memory) {
        if (memory == null) {
            return null;
        }
        
        return MemoryResponseDTO.builder()
                .id(memory.getId())
                .userId(memory.getUserId())
                .description(memory.getDescription())
                .mood(memory.getMood())
                .feelings(memory.getFeelings())
                .latitude(memory.getLatitude())
                .longitude(memory.getLongitude())
                .locationName(memory.getLocationName())
                .memoryDate(memory.getMemoryDate())
                .createdAt(memory.getCreatedAt())
                .updatedAt(memory.getUpdatedAt())
                .isDeleted(memory.isDeleted())
                .mediaFiles(toMediaFileResponseDTOs(memory.getMediaFiles()))
                .tags(toTagResponseDTOs(memory.getTags()))
                .people(toPersonResponseDTOs(memory.getPeople()))
                .build();
    }
    
    /**
     * Converts a list of MediaFile entities to MediaFileResponseDTOs.
     * 
     * @param mediaFiles the list of MediaFile entities
     * @return the list of MediaFileResponseDTOs
     */
    public List<MediaFileResponseDTO> toMediaFileResponseDTOs(List<MediaFile> mediaFiles) {
        if (mediaFiles == null) {
            return List.of();
        }
        
        return mediaFiles.stream()
                .map(this::toMediaFileResponseDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a MediaFile entity to a MediaFileResponseDTO.
     * 
     * @param mediaFile the MediaFile entity
     * @return the MediaFileResponseDTO
     */
    public MediaFileResponseDTO toMediaFileResponseDTO(MediaFile mediaFile) {
        if (mediaFile == null) {
            return null;
        }
        
        return MediaFileResponseDTO.builder()
                .id(mediaFile.getId())
                .userId(mediaFile.getUserId())
                .memoryId(mediaFile.getMemory() != null ? mediaFile.getMemory().getId() : null)
                .fileName(mediaFile.getFileName())
                .filePath(mediaFile.getFilePath())
                .fileType(mediaFile.getFileType())
                .fileSize(mediaFile.getFileSize())
                .mimeType(mediaFile.getMimeType())
                .storageProvider(mediaFile.getStorageProvider())
                .storageKey(mediaFile.getStorageKey())
                .uploadedAt(mediaFile.getUploadedAt())
                .isDeleted(mediaFile.isDeleted())
                .build();
    }
    
    /**
     * Converts a list of Tag entities to TagResponseDTOs.
     * 
     * @param tags the list of Tag entities
     * @return the list of TagResponseDTOs
     */
    public List<TagResponseDTO> toTagResponseDTOs(List<Tag> tags) {
        if (tags == null) {
            return List.of();
        }
        
        return tags.stream()
                .map(this::toTagResponseDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a Tag entity to a TagResponseDTO.
     * 
     * @param tag the Tag entity
     * @return the TagResponseDTO
     */
    public TagResponseDTO toTagResponseDTO(Tag tag) {
        if (tag == null) {
            return null;
        }
        
        return TagResponseDTO.builder()
                .id(tag.getId())
                .userId(tag.getUserId())
                .tagName(tag.getTagName())
                .tagType(tag.getTagType())
                .createdAt(tag.getCreatedAt())
                .build();
    }
    
    /**
     * Converts a list of Person entities to PersonResponseDTOs.
     * 
     * @param people the list of Person entities
     * @return the list of PersonResponseDTOs
     */
    public List<PersonResponseDTO> toPersonResponseDTOs(List<Person> people) {
        if (people == null) {
            return List.of();
        }
        
        return people.stream()
                .map(this::toPersonResponseDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a Person entity to a PersonResponseDTO.
     * 
     * @param person the Person entity
     * @return the PersonResponseDTO
     */
    public PersonResponseDTO toPersonResponseDTO(Person person) {
        if (person == null) {
            return null;
        }
        
        return PersonResponseDTO.builder()
                .id(person.getId())
                .userId(person.getUserId())
                .personName(person.getPersonName())
                .relationship(person.getRelationship())
                .createdAt(person.getCreatedAt())
                .build();
    }
    
    /**
     * Converts a MemoryCreateDTO to a Memory entity.
     * Note: This doesn't set relationships (tags, people, media files).
     * 
     * @param userId the user ID
     * @param dto the MemoryCreateDTO
     * @return the Memory entity
     */
    public Memory toEntity(UUID userId, MemoryCreateDTO dto) {
        if (dto == null) {
            return null;
        }
        
        return Memory.builder()
                .userId(userId)
                .description(dto.getDescription())
                .mood(dto.getMood())
                .feelings(dto.getFeelings())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .locationName(dto.getLocationName())
                .memoryDate(dto.getMemoryDate())
                .isDeleted(false)
                .build();
    }
    
    /**
     * Updates a Memory entity from a MemoryUpdateDTO.
     * Only updates non-null fields (partial update).
     * 
     * @param memory the Memory entity to update
     * @param dto the MemoryUpdateDTO with updated values
     */
    public void updateEntityFromDTO(Memory memory, MemoryUpdateDTO dto) {
        if (memory == null || dto == null) {
            return;
        }
        
        if (dto.getDescription() != null) {
            memory.setDescription(dto.getDescription());
        }
        
        if (dto.getMood() != null) {
            memory.setMood(dto.getMood());
        }
        
        if (dto.getFeelings() != null) {
            memory.setFeelings(dto.getFeelings());
        }
        
        if (dto.getLatitude() != null) {
            memory.setLatitude(dto.getLatitude());
        }
        
        if (dto.getLongitude() != null) {
            memory.setLongitude(dto.getLongitude());
        }
        
        if (dto.getLocationName() != null) {
            memory.setLocationName(dto.getLocationName());
        }
        
        if (dto.getMemoryDate() != null) {
            memory.setMemoryDate(dto.getMemoryDate());
        }
        
        // Note: Tags and people are handled separately in the service
        // because they involve relationship management
    }
}