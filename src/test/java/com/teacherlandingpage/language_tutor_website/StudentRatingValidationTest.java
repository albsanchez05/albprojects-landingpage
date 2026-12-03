package com.teacherlandingpage.language_tutor_website;

import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentRatingValidationTest
{
    private static Validator validator;

    @BeforeAll
    static void setUpValidator()
    {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void acceptsValidTwoDecimalFiveStarRating()
    {
        StudentRating rating = validRating();
        rating.setRating(new BigDecimal("5.00"));

        assertTrue(validator.validate(rating).isEmpty());
    }

    @Test
    void rejectsRatingWithMoreThanTwoDecimalPlaces()
    {
        StudentRating rating = validRating();
        rating.setRating(new BigDecimal("4.999"));

        assertFalse(validator.validate(rating).isEmpty());
    }

    @Test
    void rejectsRatingAboveFive()
    {
        StudentRating rating = validRating();
        rating.setRating(new BigDecimal("5.01"));

        assertFalse(validator.validate(rating).isEmpty());
    }

    @Test
    void rejectsRatingWithoutPublicationConsent()
    {
        StudentRating rating = validRating();
        rating.setPublicationConsent(false);

        assertFalse(validator.validate(rating).isEmpty());
    }

    private StudentRating validRating()
    {
        StudentRating rating = new StudentRating();
        rating.setDisplayName("Ana");
        rating.setComment("Excellent conversation lessons.");
        rating.setRating(new BigDecimal("5.00"));
        rating.setTargetLanguage("ENGLISH");
        rating.setPublicationConsent(true);
        rating.setApproved(true);
        return rating;
    }
}
