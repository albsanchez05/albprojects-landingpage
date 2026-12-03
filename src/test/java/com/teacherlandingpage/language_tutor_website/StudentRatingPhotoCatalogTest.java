package com.teacherlandingpage.language_tutor_website;

import com.teacherlandingpage.language_tutor_website.config.StudentRatingPhotoCatalog;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentRatingPhotoCatalogTest
{
    private final StudentRatingPhotoCatalog photoCatalog = new StudentRatingPhotoCatalog();

    @Test
    void allowsOnlyKnownPhotoKeys()
    {
        assertTrue(photoCatalog.isAllowed("green"));
        assertTrue(photoCatalog.isAllowed("default"));
        assertTrue(photoCatalog.isAllowed(null));
        assertTrue(photoCatalog.isAllowed(""));
        assertFalse(photoCatalog.isAllowed("../../private-file"));
    }

    @Test
    void fallsBackToDefaultForUnknownPhotoKey()
    {
        assertEquals(
            "/images/testimonials/default-avatar.svg",
            photoCatalog.path("unknown")
        );
    }
}
