ALTER TABLE contact_inquiries
    ADD COLUMN IF NOT EXISTS privacy_consent BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE contact_inquiries
    ADD COLUMN IF NOT EXISTS privacy_consent_at TIMESTAMP;

ALTER TABLE contact_inquiries
    ALTER COLUMN email TYPE VARCHAR(254),
    ALTER COLUMN target_language TYPE VARCHAR(20),
    ALTER COLUMN phone_number TYPE VARCHAR(30),
    ALTER COLUMN inquiry_reason TYPE VARCHAR(100);
