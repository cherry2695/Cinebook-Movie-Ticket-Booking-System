ALTER TABLE cities
    ADD COLUMN region_group VARCHAR(100) NOT NULL DEFAULT 'Metro' AFTER state;

UPDATE cities SET region_group = 'Hyderabad' WHERE name = 'Hyderabad';
UPDATE cities SET region_group = 'Chennai' WHERE name = 'Chennai';
UPDATE cities SET region_group = 'Bengaluru' WHERE name = 'Bengaluru';
UPDATE cities SET region_group = 'Mumbai' WHERE name = 'Mumbai';
UPDATE cities SET active = FALSE WHERE name IN ('Delhi', 'Pune');

INSERT IGNORE INTO cities (name, state, region_group, active, created_at, updated_at) VALUES
('Vijayawada', 'Andhra Pradesh', 'Andhra Pradesh', TRUE, NOW(6), NOW(6)),
('Visakhapatnam', 'Andhra Pradesh', 'Andhra Pradesh', TRUE, NOW(6), NOW(6)),
('Guntur', 'Andhra Pradesh', 'Andhra Pradesh', TRUE, NOW(6), NOW(6)),
('Tirupati', 'Andhra Pradesh', 'Andhra Pradesh', TRUE, NOW(6), NOW(6));

ALTER TABLE movies
    MODIFY COLUMN status ENUM('NOW_SHOWING', 'COMING_SOON', 'NO_LONGER_SCREENING') NOT NULL,
    ADD COLUMN rating_source VARCHAR(120) NULL AFTER rating,
    ADD COLUMN votes_label VARCHAR(60) NULL AFTER rating_source,
    ADD COLUMN formats_supported VARCHAR(120) NOT NULL DEFAULT '2D' AFTER votes_label,
    ADD COLUMN tmdb_id BIGINT NULL AFTER formats_supported,
    ADD COLUMN source_name VARCHAR(120) NOT NULL DEFAULT 'BookMyShow Verified Listing' AFTER tmdb_id,
    ADD COLUMN last_updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) AFTER source_name;

ALTER TABLE theatres
    ADD COLUMN state VARCHAR(100) NOT NULL DEFAULT 'Telangana' AFTER city_id,
    ADD COLUMN theatre_type ENUM('MULTIPLEX', 'SINGLE_SCREEN') NOT NULL DEFAULT 'MULTIPLEX' AFTER address,
    ADD COLUMN latitude DOUBLE NULL AFTER contact_info,
    ADD COLUMN longitude DOUBLE NULL AFTER latitude,
    ADD COLUMN google_maps_url VARCHAR(500) NULL AFTER longitude,
    ADD COLUMN image_url VARCHAR(500) NULL AFTER google_maps_url,
    ADD COLUMN source_name VARCHAR(120) NOT NULL DEFAULT 'Google Maps / BookMyShow' AFTER image_url,
    ADD COLUMN last_verified_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) AFTER source_name;

ALTER TABLE shows
    ADD COLUMN verified BOOLEAN NOT NULL DEFAULT TRUE AFTER status,
    ADD COLUMN source_name VARCHAR(120) NOT NULL DEFAULT 'Verified Cinema Schedule' AFTER verified;

CREATE TABLE movie_languages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    language_name VARCHAR(60) NOT NULL,
    UNIQUE KEY uk_movie_language (movie_id, language_name),
    CONSTRAINT fk_movie_languages_movie FOREIGN KEY (movie_id) REFERENCES movies (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movie_genres (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    genre_name VARCHAR(80) NOT NULL,
    UNIQUE KEY uk_movie_genre (movie_id, genre_name),
    CONSTRAINT fk_movie_genres_movie FOREIGN KEY (movie_id) REFERENCES movies (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movie_cast (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    actor_name VARCHAR(140) NOT NULL,
    role_name VARCHAR(140) NULL,
    avatar_url VARCHAR(500) NULL,
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_movie_cast_movie FOREIGN KEY (movie_id) REFERENCES movies (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movie_crew (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    member_name VARCHAR(140) NOT NULL,
    role_title VARCHAR(100) NOT NULL,
    avatar_url VARCHAR(500) NULL,
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_movie_crew_movie FOREIGN KEY (movie_id) REFERENCES movies (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE offers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    subtitle VARCHAR(300) NOT NULL,
    coupon_code VARCHAR(40) NULL,
    badge_text VARCHAR(60) NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    valid_until DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE listing_sources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_name VARCHAR(120) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    notes VARCHAR(400) NULL,
    last_synced_at DATETIME(6) NOT NULL,
    status VARCHAR(40) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
