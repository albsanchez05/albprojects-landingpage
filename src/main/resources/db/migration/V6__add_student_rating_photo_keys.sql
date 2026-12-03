ALTER TABLE student_ratings
    ADD COLUMN IF NOT EXISTS photo_key VARCHAR(50);

UPDATE student_ratings
SET photo_key = CASE display_name
    WHEN 'Mark' THEN 'green'
    WHEN 'Laura' THEN 'blue'
    WHEN 'Gabrielle' THEN 'gold'
    WHEN 'Borja' THEN 'terracotta'
    WHEN 'Carolina' THEN 'default'
    WHEN 'Adam' THEN 'green'
    WHEN 'Rajen' THEN 'blue'
    WHEN 'Ignacio' THEN 'gold'
    WHEN 'Natalia' THEN 'terracotta'
    WHEN 'Laurent' THEN 'default'
    ELSE photo_key
END
WHERE display_name IN (
    'Mark',
    'Laura',
    'Gabrielle',
    'Borja',
    'Carolina',
    'Adam',
    'Rajen',
    'Ignacio',
    'Natalia',
    'Laurent'
);
