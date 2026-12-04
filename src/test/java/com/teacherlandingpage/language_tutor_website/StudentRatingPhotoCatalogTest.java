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
        assertTrue(photoCatalog.isAllowed("female-afro-hair-style-funk-svgrepo-com"));
        assertTrue(photoCatalog.isAllowed(null));
        assertTrue(photoCatalog.isAllowed(""));
        assertFalse(photoCatalog.isAllowed("green"));
        assertFalse(photoCatalog.isAllowed("default"));
        assertFalse(photoCatalog.isAllowed("../../private-file"));
    }

    @Test
    void fallsBackToDefaultForUnknownPhotoKey()
    {
        assertEquals(
            "/images/testimonials/female-afro-hair-style-funk-svgrepo-com.svg",
            photoCatalog.path("unknown")
        );
    }

    @Test
    void exposesAllBuiltInAvatarsWithSafePaths()
    {
        assertEquals(24, photoCatalog.options().size());
        assertTrue(photoCatalog.isAllowed("female-afro-hair-style-funk-svgrepo-com"));
        assertTrue(photoCatalog.isAllowed("male-young-party-sunglasses-svgrepo-com"));
        assertTrue(photoCatalog.options().stream()
            .allMatch(option -> option.path().startsWith("/images/testimonials/")
                && option.path().endsWith(".svg")));
    }
}
