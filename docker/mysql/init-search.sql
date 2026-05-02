-- Create database for search service
CREATE DATABASE IF NOT EXISTS search_db;
USE search_db;

-- Create search_index table
CREATE TABLE IF NOT EXISTS search_index (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    memory_id CHAR(36) NOT NULL,
    user_id CHAR(36) NOT NULL,
    content TEXT NOT NULL,
    location_name VARCHAR(255),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    mood VARCHAR(20),
    memory_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    FULLTEXT INDEX idx_content (content),
    INDEX idx_user_id (user_id),
    INDEX idx_memory_date (memory_date),
    INDEX idx_location (latitude, longitude),
    INDEX idx_mood (mood),
    INDEX idx_created_at (created_at),
    INDEX idx_is_deleted (is_deleted)
);

-- Create search_tags table
CREATE TABLE IF NOT EXISTS search_tags (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    search_index_id CHAR(36) NOT NULL,
    tag_name VARCHAR(100) NOT NULL,
    tag_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (search_index_id) REFERENCES search_index(id) ON DELETE CASCADE,
    INDEX idx_search_index_id (search_index_id),
    INDEX idx_tag_name (tag_name),
    INDEX idx_tag_type (tag_type)
);

-- Create search_people table
CREATE TABLE IF NOT EXISTS search_people (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    search_index_id CHAR(36) NOT NULL,
    person_name VARCHAR(100) NOT NULL,
    relationship VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (search_index_id) REFERENCES search_index(id) ON DELETE CASCADE,
    INDEX idx_search_index_id (search_index_id),
    INDEX idx_person_name (person_name),
    INDEX idx_relationship (relationship)
);

-- Create search_history table
CREATE TABLE IF NOT EXISTS search_history (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    search_query TEXT NOT NULL,
    search_type VARCHAR(50), -- TEXT, TIME, LOCATION, PEOPLE, EVENT, COMBINED
    filters JSON,
    result_count INT DEFAULT 0,
    search_duration_ms INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_search_type (search_type),
    INDEX idx_created_at (created_at)
);

-- Create search_suggestions table
CREATE TABLE IF NOT EXISTS search_suggestions (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    suggestion_text VARCHAR(255) NOT NULL,
    suggestion_type VARCHAR(50), -- TAG, PERSON, LOCATION, EVENT
    usage_count INT DEFAULT 1,
    last_used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_suggestion (user_id, suggestion_text, suggestion_type),
    INDEX idx_user_id (user_id),
    INDEX idx_suggestion_type (suggestion_type),
    INDEX idx_usage_count (usage_count),
    INDEX idx_last_used_at (last_used_at)
);

-- Create search_analytics table
CREATE TABLE IF NOT EXISTS search_analytics (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    date DATE NOT NULL,
    search_count INT DEFAULT 0,
    avg_result_count DECIMAL(5, 2) DEFAULT 0,
    avg_search_duration_ms INT DEFAULT 0,
    most_common_search_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_date (user_id, date),
    INDEX idx_user_id (user_id),
    INDEX idx_date (date)
);

-- Create search_relevance_feedback table
CREATE TABLE IF NOT EXISTS search_relevance_feedback (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    user_id CHAR(36) NOT NULL,
    search_query TEXT NOT NULL,
    memory_id CHAR(36) NOT NULL,
    relevance_score INT NOT NULL, -- 1-5 scale
    feedback TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_search_query (search_query(100)),
    INDEX idx_memory_id (memory_id),
    INDEX idx_relevance_score (relevance_score),
    INDEX idx_created_at (created_at)
);

-- Create search_synonyms table
CREATE TABLE IF NOT EXISTS search_synonyms (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    term VARCHAR(100) NOT NULL,
    synonym VARCHAR(100) NOT NULL,
    language VARCHAR(10) DEFAULT 'en',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_term_synonym (term, synonym, language),
    INDEX idx_term (term),
    INDEX idx_synonym (synonym),
    INDEX idx_language (language)
);

-- Insert default synonyms
INSERT IGNORE INTO search_synonyms (id, term, synonym, language) VALUES
(UUID(), 'happy', 'joyful', 'en'),
(UUID(), 'happy', 'cheerful', 'en'),
(UUID(), 'sad', 'unhappy', 'en'),
(UUID(), 'sad', 'melancholy', 'en'),
(UUID(), 'memory', 'recollection', 'en'),
(UUID(), 'memory', 'remembrance', 'en'),
(UUID(), 'photo', 'picture', 'en'),
(UUID(), 'photo', 'image', 'en');

-- Create search_config table
CREATE TABLE IF NOT EXISTS search_config (
    id CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    config_key VARCHAR(100) NOT NULL,
    config_value TEXT,
    config_type VARCHAR(50) DEFAULT 'STRING',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_config_key (config_key),
    INDEX idx_config_key (config_key)
);

-- Insert default search configuration
INSERT IGNORE INTO search_config (id, config_key, config_value, config_type, description) VALUES
(UUID(), 'max_search_results', '100', 'INTEGER', 'Maximum number of search results to return'),
(UUID(), 'default_page_size', '20', 'INTEGER', 'Default number of results per page'),
(UUID(), 'search_timeout_ms', '5000', 'INTEGER', 'Search timeout in milliseconds'),
(UUID(), 'enable_fuzzy_search', 'true', 'BOOLEAN', 'Enable fuzzy search for typos'),
(UUID(), 'fuzzy_distance', '2', 'INTEGER', 'Maximum edit distance for fuzzy search'),
(UUID(), 'enable_synonyms', 'true', 'BOOLEAN', 'Enable synonym expansion'),
(UUID(), 'min_relevance_score', '0.1', 'DECIMAL', 'Minimum relevance score to include results'),
(UUID(), 'location_search_radius_km', '10', 'DECIMAL', 'Default radius for location search in kilometers');