package com.memoryjournal.mediaservice.repository;

import com.memoryjournal.mediaservice.model.MediaFile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class MediaRepositoryTest {

    @Autowired
    private MediaRepository mediaRepository;

    @Test
    void testSaveAndFindById() {
        UUID userId = UUID.randomUUID();
        UUID memoryId = UUID.randomUUID();
        
        MediaFile mediaFile = MediaFile.builder()
                .userId(userId)
                .memoryId(memoryId)
                .fileName("test.jpg")
                .filePath("/uploads/test.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/test.jpg")
                .isDeleted(false)
                .build();
        
        MediaFile savedMedia = mediaRepository.save(mediaFile);
        assertNotNull(savedMedia.getId());
        
        Optional<MediaFile> foundMedia = mediaRepository.findById(savedMedia.getId());
        assertTrue(foundMedia.isPresent());
        assertEquals(savedMedia.getId(), foundMedia.get().getId());
        assertEquals(userId, foundMedia.get().getUserId());
        assertEquals(memoryId, foundMedia.get().getMemoryId());
        assertEquals("test.jpg", foundMedia.get().getFileName());
    }

    @Test
    void testFindByUserId() {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        
        // Create media files for user 1
        MediaFile media1 = MediaFile.builder()
                .userId(userId1)
                .fileName("file1.jpg")
                .filePath("/uploads/file1.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file1.jpg")
                .build();
        
        MediaFile media2 = MediaFile.builder()
                .userId(userId1)
                .fileName("file2.jpg")
                .filePath("/uploads/file2.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(2048L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file2.jpg")
                .build();
        
        // Create media file for user 2
        MediaFile media3 = MediaFile.builder()
                .userId(userId2)
                .fileName("file3.jpg")
                .filePath("/uploads/file3.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(3072L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file3.jpg")
                .build();
        
        mediaRepository.save(media1);
        mediaRepository.save(media2);
        mediaRepository.save(media3);
        
        List<MediaFile> user1Media = mediaRepository.findByUserId(userId1);
        assertEquals(2, user1Media.size());
        
        List<MediaFile> user2Media = mediaRepository.findByUserId(userId2);
        assertEquals(1, user2Media.size());
    }

    @Test
    void testFindByMemoryId() {
        UUID userId = UUID.randomUUID();
        UUID memoryId1 = UUID.randomUUID();
        UUID memoryId2 = UUID.randomUUID();
        
        // Create media files for memory 1
        MediaFile media1 = MediaFile.builder()
                .userId(userId)
                .memoryId(memoryId1)
                .fileName("file1.jpg")
                .filePath("/uploads/file1.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file1.jpg")
                .build();
        
        MediaFile media2 = MediaFile.builder()
                .userId(userId)
                .memoryId(memoryId1)
                .fileName("file2.jpg")
                .filePath("/uploads/file2.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(2048L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file2.jpg")
                .build();
        
        // Create media file for memory 2
        MediaFile media3 = MediaFile.builder()
                .userId(userId)
                .memoryId(memoryId2)
                .fileName("file3.jpg")
                .filePath("/uploads/file3.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(3072L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file3.jpg")
                .build();
        
        mediaRepository.save(media1);
        mediaRepository.save(media2);
        mediaRepository.save(media3);
        
        List<MediaFile> memory1Media = mediaRepository.findByMemoryId(memoryId1);
        assertEquals(2, memory1Media.size());
        
        List<MediaFile> memory2Media = mediaRepository.findByMemoryId(memoryId2);
        assertEquals(1, memory2Media.size());
    }

    @Test
    void testFindByStorageKey() {
        UUID userId = UUID.randomUUID();
        String storageKey = "local://uploads/unique-file.jpg";
        
        MediaFile mediaFile = MediaFile.builder()
                .userId(userId)
                .fileName("unique-file.jpg")
                .filePath("/uploads/unique-file.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey(storageKey)
                .build();
        
        mediaRepository.save(mediaFile);
        
        Optional<MediaFile> foundMedia = mediaRepository.findByStorageKey(storageKey);
        assertTrue(foundMedia.isPresent());
        assertEquals(storageKey, foundMedia.get().getStorageKey());
        assertEquals("unique-file.jpg", foundMedia.get().getFileName());
    }

    @Test
    void testCountByUserId() {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        
        // Create 3 media files for user 1
        for (int i = 1; i <= 3; i++) {
            MediaFile mediaFile = MediaFile.builder()
                    .userId(userId1)
                    .fileName("file" + i + ".jpg")
                    .filePath("/uploads/file" + i + ".jpg")
                    .fileType(MediaFile.FileType.IMAGE)
                    .fileSize(1024L * i)
                    .mimeType("image/jpeg")
                    .storageProvider(MediaFile.StorageProvider.LOCAL)
                    .storageKey("local://uploads/file" + i + ".jpg")
                    .build();
            mediaRepository.save(mediaFile);
        }
        
        // Create 1 media file for user 2
        MediaFile mediaFile = MediaFile.builder()
                .userId(userId2)
                .fileName("other.jpg")
                .filePath("/uploads/other.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/other.jpg")
                .build();
        mediaRepository.save(mediaFile);
        
        long countUser1 = mediaRepository.countByUserId(userId1);
        assertEquals(3, countUser1);
        
        long countUser2 = mediaRepository.countByUserId(userId2);
        assertEquals(1, countUser2);
    }

    @Test
    void testFindByUserIdAndIsDeletedFalse() {
        UUID userId = UUID.randomUUID();
        
        // Create 2 non-deleted media files
        MediaFile media1 = MediaFile.builder()
                .userId(userId)
                .fileName("file1.jpg")
                .filePath("/uploads/file1.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(1024L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file1.jpg")
                .isDeleted(false)
                .build();
        
        MediaFile media2 = MediaFile.builder()
                .userId(userId)
                .fileName("file2.jpg")
                .filePath("/uploads/file2.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(2048L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file2.jpg")
                .isDeleted(false)
                .build();
        
        // Create 1 deleted media file
        MediaFile media3 = MediaFile.builder()
                .userId(userId)
                .fileName("file3.jpg")
                .filePath("/uploads/file3.jpg")
                .fileType(MediaFile.FileType.IMAGE)
                .fileSize(3072L)
                .mimeType("image/jpeg")
                .storageProvider(MediaFile.StorageProvider.LOCAL)
                .storageKey("local://uploads/file3.jpg")
                .isDeleted(true)
                .build();
        
        mediaRepository.save(media1);
        mediaRepository.save(media2);
        mediaRepository.save(media3);
        
        List<MediaFile> nonDeletedMedia = mediaRepository.findByUserIdAndIsDeletedFalse(userId);
        assertEquals(2, nonDeletedMedia.size());
        
        // Verify only non-deleted files are returned
        for (MediaFile media : nonDeletedMedia) {
            assertFalse(media.isDeleted());
        }
    }
}