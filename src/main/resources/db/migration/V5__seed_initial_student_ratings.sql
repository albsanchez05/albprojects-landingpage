INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Mark',
    'The lessons helped me communicate with more confidence in everyday conversations.',
    5.00,
    'SPANISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Mark'
      AND target_language = 'SPANISH'
      AND comment = 'The lessons helped me communicate with more confidence in everyday conversations.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Laura',
    'Practical activities made it easier to prepare for meetings and professional conversations.',
    5.00,
    'SPANISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Laura'
      AND target_language = 'SPANISH'
      AND comment = 'Practical activities made it easier to prepare for meetings and professional conversations.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Gabrielle',
    'The classes are focused, friendly, and adapted to my personal goals.',
    5.00,
    'SPANISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Gabrielle'
      AND target_language = 'SPANISH'
      AND comment = 'The classes are focused, friendly, and adapted to my personal goals.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Borja',
    'Las clases son prácticas y me han ayudado a expresarme con más naturalidad.',
    5.00,
    'ENGLISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Borja'
      AND target_language = 'ENGLISH'
      AND comment = 'Las clases son prácticas y me han ayudado a expresarme con más naturalidad.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Carolina',
    'El plan se adaptó a mis objetivos y cada sesión tuvo actividades útiles y claras.',
    5.00,
    'ENGLISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Carolina'
      AND target_language = 'ENGLISH'
      AND comment = 'El plan se adaptó a mis objetivos y cada sesión tuvo actividades útiles y claras.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Adam',
    'Each lesson gives me useful ways to practise and improve my speaking.',
    5.00,
    'SPANISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Adam'
      AND target_language = 'SPANISH'
      AND comment = 'Each lesson gives me useful ways to practise and improve my speaking.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Rajen',
    'The personalised plan helped me feel more prepared for real work situations.',
    5.00,
    'SPANISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Rajen'
      AND target_language = 'SPANISH'
      AND comment = 'The personalised plan helped me feel more prepared for real work situations.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Ignacio',
    'He ganado confianza para participar en conversaciones cotidianas en español.',
    5.00,
    'ENGLISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Ignacio'
      AND target_language = 'ENGLISH'
      AND comment = 'He ganado confianza para participar en conversaciones cotidianas en español.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Natalia',
    'Las actividades son claras, dinámicas y relacionadas con mis objetivos personales.',
    5.00,
    'ENGLISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Natalia'
      AND target_language = 'ENGLISH'
      AND comment = 'Las actividades son claras, dinámicas y relacionadas con mis objetivos personales.'
);

INSERT INTO student_ratings (
    display_name,
    comment,
    rating,
    target_language,
    approved,
    publication_consent,
    publication_consent_at,
    created_at,
    updated_at
)
SELECT
    'Laurent',
    'Ahora puedo expresarme mejor y mantener conversaciones con mayor naturalidad.',
    5.00,
    'ENGLISH',
    TRUE,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM student_ratings
    WHERE display_name = 'Laurent'
      AND target_language = 'ENGLISH'
      AND comment = 'Ahora puedo expresarme mejor y mantener conversaciones con mayor naturalidad.'
);
