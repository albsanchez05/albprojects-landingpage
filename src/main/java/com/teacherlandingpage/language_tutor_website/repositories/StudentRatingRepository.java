package com.teacherlandingpage.language_tutor_website.repositories;

import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRatingRepository extends JpaRepository<StudentRating, Long>
{
    List<StudentRating> findAllByOrderByCreatedAtDesc();

    @Query("""
        SELECT rating
        FROM StudentRating rating
        WHERE rating.targetLanguage = :targetLanguage
          AND rating.rating = 5.00
          AND rating.approved = true
          AND rating.publicationConsent = true
        ORDER BY rating.createdAt DESC
        """)
    List<StudentRating> findPublicFiveStarRatingsByLanguage(
        @Param("targetLanguage") String targetLanguage
    );
}
