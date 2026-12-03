package com.teacherlandingpage.language_tutor_website;

import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import com.teacherlandingpage.language_tutor_website.repositories.StudentRatingRepository;
import com.teacherlandingpage.language_tutor_website.services.StudentRatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentRatingServiceTest
{
    @Mock
    private StudentRatingRepository studentRatingRepository;

    private StudentRatingService studentRatingService;

    @BeforeEach
    void setUp()
    {
        studentRatingService = new StudentRatingService(studentRatingRepository);
    }

    @Test
    void returnsPublishedFiveStarRatingsForNormalizedLanguage()
    {
        StudentRating rating = new StudentRating();
        rating.setRating(new BigDecimal("5.00"));
        List<StudentRating> expectedRatings = List.of(rating);
        when(studentRatingRepository.findPublicFiveStarRatingsByLanguage("ENGLISH"))
            .thenReturn(expectedRatings);

        List<StudentRating> actualRatings = studentRatingService.findPublishedFiveStarRatings(" english ");

        assertEquals(expectedRatings, actualRatings);
        verify(studentRatingRepository).findPublicFiveStarRatingsByLanguage("ENGLISH");
    }

    @Test
    void rejectsUnsupportedLanguage()
    {
        assertThrows(
            IllegalArgumentException.class,
            () -> studentRatingService.findPublishedFiveStarRatings("FRENCH")
        );
    }
}
