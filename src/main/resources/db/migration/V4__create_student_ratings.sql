CREATE TABLE IF NOT EXISTS student_ratings (
    id BIGSERIAL PRIMARY KEY,
    display_name VARCHAR(100) NOT NULL,
    comment VARCHAR(1000) NOT NULL,
    rating NUMERIC(3,2) NOT NULL CHECK (rating BETWEEN 0.00 AND 5.00),
    target_language VARCHAR(20) NOT NULL CHECK (target_language IN ('ENGLISH', 'SPANISH')),
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    publication_consent BOOLEAN NOT NULL DEFAULT FALSE,
    publication_consent_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_student_ratings_public_language
    ON student_ratings (target_language, rating, approved, publication_consent, created_at DESC);
