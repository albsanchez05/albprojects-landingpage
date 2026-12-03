package com.teacherlandingpage.language_tutor_website.config;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component("studentRatingPhotoCatalog")
public class StudentRatingPhotoCatalog
{
    private static final String DEFAULT_KEY = "default";
    private static final Map<String, String> PHOTO_PATHS = Map.of(
        DEFAULT_KEY, "/images/testimonials/default-avatar.svg",
        "green", "/images/testimonials/avatar-green.svg",
        "blue", "/images/testimonials/avatar-blue.svg",
        "gold", "/images/testimonials/avatar-gold.svg",
        "terracotta", "/images/testimonials/avatar-terracotta.svg"
    );

    public List<String> keys()
    {
        return List.copyOf(PHOTO_PATHS.keySet());
    }

    public boolean isAllowed(String photoKey)
    {
        return photoKey == null || photoKey.isBlank() || PHOTO_PATHS.containsKey(photoKey);
    }

    public String path(String photoKey)
    {
        if (photoKey == null || photoKey.isBlank()) {
            return PHOTO_PATHS.get(DEFAULT_KEY);
        }
        return PHOTO_PATHS.getOrDefault(photoKey, PHOTO_PATHS.get(DEFAULT_KEY));
    }
}
