package com.teacherlandingpage.language_tutor_website.config;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@Component("studentRatingPhotoCatalog")
public class StudentRatingPhotoCatalog
{
    private static final String DEFAULT_KEY = "female-afro-hair-style-funk-svgrepo-com";
    private static final Map<String, String> PHOTO_PATHS;

    static
    {
        Map<String, String> paths = new LinkedHashMap<>();
        addAvatar(paths, "female-afro-hair-style-funk-svgrepo-com");
        addAvatar(paths, "female-asian-chinese-oriental-svgrepo-com");
        addAvatar(paths, "female-asian-cute-svgrepo-com");
        addAvatar(paths, "female-emo-alternative-shaved-dark-rock-svgrepo-com");
        addAvatar(paths, "female-ginger-hair-short-redhead-svgrepo-com");
        addAvatar(paths, "female-glasses-nerd-gerk-student-svgrepo-com");
        addAvatar(paths, "female-indian-svgrepo-com");
        addAvatar(paths, "female-rock-star-sunglasses-svgrepo-com");
        addAvatar(paths, "female-shaved-alternative-svgrepo-com");
        addAvatar(paths, "female-shaved-bald-sunglasses-alternatie-svgrepo-com");
        addAvatar(paths, "female-short-hair-style-svgrepo-com");
        addAvatar(paths, "female-young-glasses-short-hair-student-svgrepo-com");
        addAvatar(paths, "male-afro-hair-beard-svgrepo-com");
        addAvatar(paths, "male-bald-young-bouncer-shaved-sunglasses-svgrepo-com");
        addAvatar(paths, "male-beard-doctor-smart-svgrepo-com");
        addAvatar(paths, "male-emo-young-makeup-dark-alternative-svgrepo-com");
        addAvatar(paths, "male-glasses-afro-american-hair-style-svgrepo-com");
        addAvatar(paths, "male-hipster-beard-moustache-svgrepo-com");
        addAvatar(paths, "male-hipster-moustache-circus-svgrepo-com");
        addAvatar(paths, "male-punk-alternative-industrial-rock-svgrepo-com");
        addAvatar(paths, "male-smart-young-student-svgrepo-com");
        addAvatar(paths, "male-young-hair-style-sunglasses-party-svgrepo-com");
        addAvatar(paths, "male-young-metalhead-rock-alternative-short-hair-svgrepo-com");
        addAvatar(paths, "male-young-party-sunglasses-svgrepo-com");
        PHOTO_PATHS = Collections.unmodifiableMap(paths);
    }

    private static void addAvatar(Map<String, String> paths, String key)
    {
        paths.put(key, "/images/testimonials/" + key + ".svg");
    }

    public record PhotoOption(String key, String path)
    {
    }

    public List<String> keys()
    {
        return List.copyOf(PHOTO_PATHS.keySet());
    }

    public List<PhotoOption> options()
    {
        List<PhotoOption> options = new ArrayList<>();
        PHOTO_PATHS.forEach((key, path) -> options.add(new PhotoOption(key, path)));
        return options;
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
