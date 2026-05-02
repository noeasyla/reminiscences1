-- Create database for media service
CREATE DATABASE IF NOT EXISTS media_db;
USE media_db;

-- Create media_files table
CREATE TABLE IF NOT EXISTS media_files (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    memory_id CHAR(36),
    file_name VARCHAR(255) NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(20) NOT NULL, -- IMAGE, VIDEO, AUDIO, DOCUMENT
    mime_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    width INT,
    height INT,
    duration_seconds INT, -- For videos/audio
    storage_provider VARCHAR(50) DEFAULT 'LOCAL', -- LOCAL, S3, AZURE, GCP
    storage_key VARCHAR(500),
    storage_bucket VARCHAR(255),
    thumbnail_path VARCHAR(500),
    compression_quality INT DEFAULT 85,
    is_compressed BOOLEAN DEFAULT FALSE,
    is_public BOOLEAN DEFAULT FALSE,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_accessed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    access_count INT DEFAULT 0,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_memory_id (memory_id),
    INDEX idx_file_type (file_type),
    INDEX idx_uploaded_at (uploaded_at),
    INDEX idx_storage_provider (storage_provider),
    INDEX idx_is_deleted (is_deleted)
);

-- Create media_metadata table
CREATE TABLE IF NOT EXISTS media_metadata (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    media_id CHAR(36) NOT NULL,
    metadata_key VARCHAR(100) NOT NULL,
    metadata_value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (media_id) REFERENCES media_files(id) ON DELETE CASCADE,
    UNIQUE KEY unique_media_metadata (media_id, metadata_key),
    INDEX idx_media_id (media_id),
    INDEX idx_metadata_key (metadata_key)
);

-- Create media_access_logs table
CREATE TABLE IF NOT EXISTS media_access_logs (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    media_id CHAR(36) NOT NULL,
    user_id CHAR(36),
    access_type VARCHAR(50) NOT NULL, -- VIEW, DOWNLOAD, STREAM, DELETE
    ip_address VARCHAR(45),
    user_agent TEXT,
    accessed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (media_id) REFERENCES media_files(id) ON DELETE CASCADE,
    INDEX idx_media_id (media_id),
    INDEX idx_user_id (user_id),
    INDEX idx_access_type (access_type),
    INDEX idx_accessed_at (accessed_at)
);

-- Create storage_quotas table
CREATE TABLE IF NOT EXISTS storage_quotas (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    storage_provider VARCHAR(50) NOT NULL,
    quota_bytes BIGINT DEFAULT 1073741824, -- 1GB default
    used_bytes BIGINT DEFAULT 0,
    file_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_storage (user_id, storage_provider),
    INDEX idx_user_id (user_id),
    INDEX idx_storage_provider (storage_provider)
);

-- Create media_processing_queue table
CREATE TABLE IF NOT EXISTS media_processing_queue (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    media_id CHAR(36) NOT NULL,
    process_type VARCHAR(50) NOT NULL, -- COMPRESS, THUMBNAIL, TRANSCODE, WATERMARK
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, PROCESSING, COMPLETED, FAILED
    priority INT DEFAULT 5,
    attempts INT DEFAULT 0,
    error_message TEXT,
    scheduled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    FOREIGN KEY (media_id) REFERENCES media_files(id) ON DELETE CASCADE,
    INDEX idx_media_id (media_id),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_scheduled_at (scheduled_at)
);

-- Create compression_profiles table
CREATE TABLE IF NOT EXISTS compression_profiles (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    profile_name VARCHAR(100) NOT NULL,
    file_type VARCHAR(20) NOT NULL,
    max_width INT,
    max_height INT,
    quality INT DEFAULT 85,
    format VARCHAR(20),
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_profile_file_type (profile_name, file_type),
    INDEX idx_file_type (file_type),
    INDEX idx_enabled (enabled)
);

-- Insert default compression profiles
INSERT IGNORE INTO compression_profiles (id, profile_name, file_type, max_width, max_height, quality, format) VALUES
(UUID(), 'thumbnail', 'IMAGE', 150, 150, 75, 'JPEG'),
(UUID(), 'preview', 'IMAGE', 800, 600, 85, 'JPEG'),
(UUID(), 'web_optimized', 'IMAGE', 1920, 1080, 90, 'WEBP'),
(UUID(), 'video_preview', 'VIDEO', 640, 480, NULL, 'MP4');