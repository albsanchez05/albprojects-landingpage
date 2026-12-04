UPDATE student_ratings
SET photo_key = CASE display_name
    WHEN 'Mark' THEN 'male-smart-young-student-svgrepo-com'
    WHEN 'Laura' THEN 'female-asian-cute-svgrepo-com'
    WHEN 'Gabrielle' THEN 'female-glasses-nerd-gerk-student-svgrepo-com'
    WHEN 'Borja' THEN 'male-hipster-beard-moustache-svgrepo-com'
    WHEN 'Carolina' THEN 'female-ginger-hair-short-redhead-svgrepo-com'
    WHEN 'Adam' THEN 'male-afro-hair-beard-svgrepo-com'
    WHEN 'Rajen' THEN 'male-beard-doctor-smart-svgrepo-com'
    WHEN 'Ignacio' THEN 'male-punk-alternative-industrial-rock-svgrepo-com'
    WHEN 'Natalia' THEN 'female-indian-svgrepo-com'
    WHEN 'Laurent' THEN 'male-hipster-moustache-circus-svgrepo-com'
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
