package com.teacherlandingpage.language_tutor_website.services;

import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import com.teacherlandingpage.language_tutor_website.models.StudentRatingSubmission;
import com.teacherlandingpage.language_tutor_website.repositories.StudentRatingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class StudentRatingService
{
    private final StudentRatingRepository studentRatingRepository;

    public StudentRatingService(StudentRatingRepository studentRatingRepository)
    {
        this.studentRatingRepository = studentRatingRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentRating> findPublishedFiveStarRatings(String targetLanguage)
    {
        String normalizedLanguage = normalizeTargetLanguage(targetLanguage);
        return studentRatingRepository.findPublicFiveStarRatingsByLanguage(normalizedLanguage);
    }

    @Transactional
    public StudentRating submit(StudentRatingSubmission submission)
    {
        StudentRating rating = new StudentRating();
        rating.setDisplayName(submission.getDisplayName());
        rating.setComment(submission.getComment());
        rating.setRating(submission.getRating());
        rating.setTargetLanguage(normalizeTargetLanguage(submission.getTargetLanguage()));
        rating.setPhotoKey(normalizePhotoKey(submission.getPhotoKey()));
        rating.setPublicationConsent(submission.isPublicationConsent());
        rating.setApproved(false);
        return studentRatingRepository.save(rating);
    }

    private String normalizeTargetLanguage(String targetLanguage)
    {
        String normalizedLanguage = targetLanguage == null
            ? ""
            : targetLanguage.trim().toUpperCase(Locale.ROOT);

        if (!"ENGLISH".equals(normalizedLanguage) && !"SPANISH".equals(normalizedLanguage)) {
            throw new IllegalArgumentException("Unsupported target language: " + targetLanguage);
        }

        return normalizedLanguage;
    }

    private String normalizePhotoKey(String photoKey)
    {
        return photoKey == null || photoKey.isBlank()
            ? "female-afro-hair-style-funk-svgrepo-com"
            : photoKey;
    }
}
