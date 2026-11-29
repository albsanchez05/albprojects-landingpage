ALTER TABLE lesson_packages
    ADD COLUMN IF NOT EXISTS level_code VARCHAR(255);

ALTER TABLE lesson_packages
    ADD COLUMN IF NOT EXISTS group_class BOOLEAN DEFAULT FALSE;

ALTER TABLE contact_inquiries
    ADD COLUMN IF NOT EXISTS inquiry_reason VARCHAR(255);

UPDATE lesson_packages
SET level_code = CASE
    WHEN LOWER(title) LIKE '%beginner%' OR LOWER(title) LIKE '%basico%' THEN 'basico'
    WHEN LOWER(title) LIKE '%intermediate%' OR LOWER(title) LIKE '%intermedio%' THEN 'intermedio'
    WHEN LOWER(title) LIKE '%advanced%' OR LOWER(title) LIKE '%avanzado%' THEN 'avanzado'
    WHEN LOWER(title) LIKE '%conversational%' OR LOWER(title) LIKE '%conversacional%' THEN 'conversacional'
    ELSE level_code
END
WHERE level_code IS NULL OR TRIM(level_code) = '';

UPDATE lesson_packages
SET group_class = FALSE
WHERE group_class IS NULL;

INSERT INTO lesson_packages
    (title, target_language, level_code, group_class, description, hourly_rate)
SELECT 'Spanish Group Lessons', 'SPANISH', 'grupo', TRUE,
       'Learn Spanish in small groups of 3 to 5 students.', 15.00
WHERE NOT EXISTS (
    SELECT 1
    FROM lesson_packages
    WHERE target_language = 'SPANISH' AND group_class = TRUE
);

INSERT INTO lesson_packages
    (title, target_language, level_code, group_class, description, hourly_rate)
SELECT 'Clases grupales de Inglés', 'ENGLISH', 'grupo', TRUE,
       'Aprende inglés en grupos reducidos de 3 a 5 estudiantes.', 15.00
WHERE NOT EXISTS (
    SELECT 1
    FROM lesson_packages
    WHERE target_language = 'ENGLISH' AND group_class = TRUE
);

ALTER TABLE lesson_packages
    ALTER COLUMN level_code SET NOT NULL;

ALTER TABLE lesson_packages
    ALTER COLUMN group_class SET NOT NULL;
