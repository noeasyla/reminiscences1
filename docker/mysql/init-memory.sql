-- Create database for memory service
CREATE DATABASE IF NOT EXISTS memory_db;
USE memory_db;

-- Create memories table
CREATE TABLE IF NOT EXISTS memories (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    description TEXT NOT NULL,
    mood VARCHAR(20),
    feelings TEXT,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    location_name VARCHAR(255),
    memory_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_user_id (user_id),
    INDEX idx_memory_date (memory_date),
    INDEX idx_location (latitude, longitude),
    INDEX idx_mood (mood),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX idx_description (description)
);

-- Create tags table
CREATE TABLE IF NOT EXISTS tags (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    tag_name VARCHAR(100) NOT NULL,
    tag_type VARCHAR(50) DEFAULT 'CATEGORY',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_tag (user_id, tag_name),
    INDEX idx_user_id (user_id),
    INDEX idx_tag_type (tag_type)
);

-- Create memory_tags junction table
CREATE TABLE IF NOT EXISTS memory_tags (
    memory_id CHAR(36) NOT NULL,
    tag_id CHAR(36) NOT NULL,
    tagged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (memory_id, tag_id),
    FOREIGN KEY (memory_id) REFERENCES memories(id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE,
    INDEX idx_memory_id (memory_id),
    INDEX idx_tag_id (tag_id)
);

-- Create people table
CREATE TABLE IF NOT EXISTS people (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    person_name VARCHAR(100) NOT NULL,
    relationship VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_person (user_id, person_name),
    INDEX idx_user_id (user_id),
    INDEX idx_relationship (relationship)
);

-- Create memory_people junction table
CREATE TABLE IF NOT EXISTS memory_people (
    memory_id CHAR(36) NOT NULL,
    person_id CHAR(36) NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (memory_id, person_id),
    FOREIGN KEY (memory_id) REFERENCES memories(id) ON DELETE CASCADE,
    FOREIGN KEY (person_id) REFERENCES people(id) ON DELETE CASCADE,
    INDEX idx_memory_id (memory_id),
    INDEX idx_person_id (person_id)
);

-- Create media references table (links to media service)
CREATE TABLE IF NOT EXISTS media_references (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    memory_id CHAR(36) NOT NULL,
    media_id CHAR(36) NOT NULL,
    media_type VARCHAR(20) NOT NULL,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (memory_id) REFERENCES memories(id) ON DELETE CASCADE,
    INDEX idx_memory_id (memory_id),
    INDEX idx_media_id (media_id),
    INDEX idx_media_type (media_type)
);

-- Create memory statistics table
CREATE TABLE IF NOT EXISTS memory_statistics (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    year INT NOT NULL,
    month INT NOT NULL,
    memory_count INT DEFAULT 0,
    avg_mood_score DECIMAL(3, 2),
    top_location VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_year_month (user_id, year, month),
    INDEX idx_user_id (user_id),
    INDEX idx_year_month (year, month)
);