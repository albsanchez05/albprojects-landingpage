package com.teacherlandingpage.language_tutor_website;

import com.teacherlandingpage.language_tutor_website.models.ContactInquiry;
import com.teacherlandingpage.language_tutor_website.models.LessonPackage;
import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import com.teacherlandingpage.language_tutor_website.repositories.ContactInquiryRepository;
import com.teacherlandingpage.language_tutor_website.repositories.LessonPackageRepository;
import com.teacherlandingpage.language_tutor_website.repositories.StudentRatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebsiteMvcTests
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LessonPackageRepository lessonPackageRepository;

    @Autowired
    private ContactInquiryRepository contactInquiryRepository;

    @Autowired
    private StudentRatingRepository studentRatingRepository;

    @BeforeEach
    void clearRepositories()
    {
        contactInquiryRepository.deleteAll();
        studentRatingRepository.deleteAll();
        lessonPackageRepository.deleteAll();
    }

    @Test
    void learnEnglishRendersDatabaseCatalogAndGroupPackage() throws Exception
    {
        lessonPackageRepository.save(new LessonPackage(
            "English Beginner",
            "ENGLISH",
            "basico",
            "Learn English from scratch",
            new BigDecimal("25.00")
        ));
        lessonPackageRepository.save(new LessonPackage(
            "English Group",
            "ENGLISH",
            "grupo",
            "Learn English in a small group",
            new BigDecimal("15.00"),
            true
        ));

        mockMvc.perform(get("/learn-english"))
            .andExpect(status().isOk())
            .andExpect(view().name("lessons"))
            .andExpect(content().string(containsString("English Beginner")))
            .andExpect(content().string(containsString("€25.00")))
            .andExpect(content().string(containsString("English Group")));
    }

    @Test
    void learnSpanishRendersDatabaseCatalog() throws Exception
    {
        lessonPackageRepository.save(new LessonPackage(
            "Spanish Intermediate",
            "SPANISH",
            "intermedio",
            "Improve your Spanish",
            new BigDecimal("30.00")
        ));

        mockMvc.perform(get("/learn-spanish"))
            .andExpect(status().isOk())
            .andExpect(view().name("lessons"))
            .andExpect(content().string(containsString("Spanish Intermediate")))
            .andExpect(content().string(containsString("€30.00")));
    }

    @Test
    void lessonsRenderOnlyPublishedFiveStarRatingsForLanguage() throws Exception
    {
        StudentRating publishedRating = new StudentRating();
        publishedRating.setDisplayName("Ana");
        publishedRating.setComment("The English lessons helped me speak with confidence.");
        publishedRating.setRating(new BigDecimal("5.00"));
        publishedRating.setTargetLanguage("ENGLISH");
        publishedRating.setApproved(true);
        publishedRating.setPublicationConsent(true);
        studentRatingRepository.save(publishedRating);

        StudentRating unapprovedRating = new StudentRating();
        unapprovedRating.setDisplayName("Private Student");
        unapprovedRating.setComment("This testimonial should remain private.");
        unapprovedRating.setRating(new BigDecimal("5.00"));
        unapprovedRating.setTargetLanguage("ENGLISH");
        unapprovedRating.setApproved(false);
        unapprovedRating.setPublicationConsent(true);
        studentRatingRepository.save(unapprovedRating);

        StudentRating lowerRating = new StudentRating();
        lowerRating.setDisplayName("Lower Rating");
        lowerRating.setComment("This lower rating should not be shown.");
        lowerRating.setRating(new BigDecimal("4.50"));
        lowerRating.setTargetLanguage("ENGLISH");
        lowerRating.setApproved(true);
        lowerRating.setPublicationConsent(true);
        studentRatingRepository.save(lowerRating);

        mockMvc.perform(get("/learn-english"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("The English lessons helped me speak with confidence.")))
            .andExpect(content().string(not(containsString("This testimonial should remain private."))))
            .andExpect(content().string(not(containsString("This lower rating should not be shown."))));
    }

    @Test
    void spanishLessonsRenderOnlyPublishedSpanishRatings() throws Exception
    {
        StudentRating spanishRating = new StudentRating();
        spanishRating.setDisplayName("María");
        spanishRating.setComment("Las clases me ayudaron a hablar con más confianza.");
        spanishRating.setRating(new BigDecimal("5.00"));
        spanishRating.setTargetLanguage("SPANISH");
        spanishRating.setApproved(true);
        spanishRating.setPublicationConsent(true);
        studentRatingRepository.save(spanishRating);

        StudentRating englishRating = new StudentRating();
        englishRating.setDisplayName("English Student");
        englishRating.setComment("This English testimonial must not appear here.");
        englishRating.setRating(new BigDecimal("5.00"));
        englishRating.setTargetLanguage("ENGLISH");
        englishRating.setApproved(true);
        englishRating.setPublicationConsent(true);
        studentRatingRepository.save(englishRating);

        mockMvc.perform(get("/learn-spanish"))
            .andExpect(status().isOk())
            .andExpect(view().name("lessons"))
            .andExpect(content().string(containsString("Las clases me ayudaron a hablar con más confianza.")))
            .andExpect(content().string(not(containsString("This English testimonial must not appear here."))));
    }

    @Test
    void lessonsOmitRatingsSectionWhenNoPublishedRatingsExist() throws Exception
    {
        mockMvc.perform(get("/learn-english"))
            .andExpect(status().isOk())
            .andExpect(content().string(not(containsString("Student Testimonials"))))
            .andExpect(content().string(not(containsString("data-ratings-carousel"))));

        mockMvc.perform(get("/learn-spanish"))
            .andExpect(status().isOk())
            .andExpect(content().string(not(containsString("Student Testimonials"))))
            .andExpect(content().string(not(containsString("data-ratings-carousel"))));
    }

    @Test
    void publicRatingPageIsAvailableForBothLanguages() throws Exception
    {
        mockMvc.perform(get("/rate").param("lang", "ENGLISH"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-rating"))
            .andExpect(content().string(containsString("Enviar valoración")));

        mockMvc.perform(get("/rate").param("lang", "SPANISH"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-rating"))
            .andExpect(content().string(containsString("Submit Rating")))
            .andExpect(content().string(containsString("avatar-catalog")))
            .andExpect(content().string(containsString("female-afro-hair-style-funk-svgrepo-com.svg")));
    }

    @Test
    void validPublicRatingSubmissionIsSavedUnapproved() throws Exception
    {
        mockMvc.perform(post("/rate")
                .with(csrf())
                .param("displayName", "Anonymous")
                .param("comment", "The lessons were practical and useful.")
                .param("rating", "5.00")
                .param("targetLanguage", "ENGLISH")
                .param("photoKey", "male-smart-young-student-svgrepo-com")
                .param("publicationConsent", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/rate?lang=ENGLISH&submitted=true"));

        StudentRating savedRating = studentRatingRepository.findAll().get(0);
        org.junit.jupiter.api.Assertions.assertFalse(savedRating.isApproved());
        org.junit.jupiter.api.Assertions.assertEquals(
            "male-smart-young-student-svgrepo-com",
            savedRating.getPhotoKey()
        );
    }

    @Test
    void invalidPublicRatingSubmissionDoesNotPersist() throws Exception
    {
        mockMvc.perform(post("/rate")
                .with(csrf())
                .param("displayName", "A")
                .param("comment", "Short")
                .param("rating", "5.001")
                .param("targetLanguage", "ENGLISH"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-rating"));

        org.junit.jupiter.api.Assertions.assertEquals(0, studentRatingRepository.count());
    }

    @Test
    void publicRatingSubmissionRequiresPublicationConsent() throws Exception
    {
        mockMvc.perform(post("/rate")
                .with(csrf())
                .param("displayName", "Anonymous")
                .param("comment", "The lessons were practical and useful.")
                .param("rating", "5.00")
                .param("targetLanguage", "ENGLISH")
                .param("photoKey", "female-afro-hair-style-funk-svgrepo-com"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-rating"));

        org.junit.jupiter.api.Assertions.assertEquals(0, studentRatingRepository.count());
    }

    @Test
    void honeypotPublicRatingSubmissionDoesNotPersist() throws Exception
    {
        mockMvc.perform(post("/rate")
                .with(csrf())
                .param("displayName", "Anonymous")
                .param("comment", "The lessons were practical and useful.")
                .param("rating", "5.00")
                .param("targetLanguage", "ENGLISH")
                .param("publicationConsent", "true")
                .param("website", "spam"))
            .andExpect(status().isOk())
            .andExpect(view().name("student-rating"));

        org.junit.jupiter.api.Assertions.assertEquals(0, studentRatingRepository.count());
    }

    @Test
    void lessonsPageRendersWhenGroupPackageIsMissing() throws Exception
    {
        lessonPackageRepository.save(new LessonPackage(
            "English Beginner",
            "ENGLISH",
            "basico",
            "Learn English from scratch",
            new BigDecimal("25.00")
        ));

        mockMvc.perform(get("/learn-english"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("English Beginner")))
            .andExpect(content().string(not(containsString("Small Group Workshops"))));
    }

    @Test
    void contactFormIsRenderedForBothLanguages() throws Exception
    {
        mockMvc.perform(get("/contact").param("lang", "ENGLISH"))
            .andExpect(status().isOk())
            .andExpect(view().name("contact"))
            .andExpect(content().string(containsString("Tu nombre")));

        mockMvc.perform(get("/contact").param("lang", "SPANISH"))
            .andExpect(status().isOk())
            .andExpect(view().name("contact"))
            .andExpect(content().string(containsString("Your Name")));
    }

    @Test
    void invalidContactSubmissionDoesNotPersist() throws Exception
    {
        mockMvc.perform(post("/contact")
                .with(csrf())
                .param("studentName", "")
                .param("email", "invalid-email")
                .param("targetLanguage", "ENGLISH")
                .param("phoneNumber", "")
                .param("message", "short"))
            .andExpect(status().isOk())
            .andExpect(view().name("contact"))
            .andExpect(content().string(containsString("Please enter your name")));

        org.junit.jupiter.api.Assertions.assertEquals(0, contactInquiryRepository.count());
    }

    @Test
    void validContactSubmissionPersistsAndRedirects() throws Exception
    {
        mockMvc.perform(post("/contact")
                .with(csrf())
                .param("studentName", "Jane Doe")
                .param("email", "jane@example.com")
                .param("targetLanguage", "ENGLISH")
                .param("phoneNumber", "+34 600 000 000")
                .param("message", "I would like to improve my conversation skills.")
                .param("inquiryReason", "English Beginner")
                .param("privacyConsent", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/contact?lang=ENGLISH"));

        org.junit.jupiter.api.Assertions.assertEquals(1, contactInquiryRepository.count());
    }

    @Test
    void adminRequiresAuthenticationButAllowsAdminUsers() throws Exception
    {
        mockMvc.perform(get("/admin/inquiries"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/login"));

        mockMvc.perform(get("/admin/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-login"));

        mockMvc.perform(get("/admin/inquiries")
                .with(user("test-admin").roles("ADMIN")))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-inquiries"));
    }

    @Test
    void ratingsRequireAuthentication()
    {
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
            mockMvc.perform(get("/admin/ratings"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"))
        );
    }

    @Test
    void adminRatingFormRendersVisualAvatarCatalogue()
    {
        org.junit.jupiter.api.Assertions.assertDoesNotThrow(() ->
            mockMvc.perform(get("/admin/ratings")
                    .with(user("test-admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-ratings"))
                .andExpect(content().string(containsString("avatar-catalog")))
                .andExpect(content().string(containsString("male-smart-young-student-svgrepo-com.svg")))
        );
    }

    @Test
    void adminCanCreateStudentRating() throws Exception
    {
        mockMvc.perform(post("/admin/ratings")
                .with(user("test-admin").roles("ADMIN"))
                .with(csrf())
                .param("displayName", "Ana")
                .param("comment", "Excellent conversation lessons.")
                .param("rating", "5.00")
                .param("targetLanguage", "ENGLISH")
                .param("publicationConsent", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/ratings"));

        org.junit.jupiter.api.Assertions.assertEquals(1, studentRatingRepository.count());
    }

    @Test
    void invalidStudentRatingDoesNotPersist() throws Exception
    {
        mockMvc.perform(post("/admin/ratings")
                .with(user("test-admin").roles("ADMIN"))
                .with(csrf())
                .param("displayName", "A")
                .param("comment", "Short")
                .param("rating", "5.001")
                .param("targetLanguage", "ENGLISH"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-ratings"));

        org.junit.jupiter.api.Assertions.assertEquals(0, studentRatingRepository.count());
    }

    @Test
    void adminCanToggleApprovalAndDeleteStudentRating() throws Exception
    {
        StudentRating rating = new StudentRating();
        rating.setDisplayName("Ana");
        rating.setComment("Excellent conversation lessons.");
        rating.setRating(new BigDecimal("5.00"));
        rating.setTargetLanguage("ENGLISH");
        rating.setPublicationConsent(true);
        StudentRating savedRating = studentRatingRepository.save(rating);

        mockMvc.perform(post("/admin/ratings/{id}/toggle-approval", savedRating.getId())
                .with(user("test-admin").roles("ADMIN"))
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/ratings"));

        org.junit.jupiter.api.Assertions.assertTrue(
            studentRatingRepository.findById(savedRating.getId()).orElseThrow().isApproved()
        );

        mockMvc.perform(post("/admin/ratings/{id}/delete", savedRating.getId())
                .with(user("test-admin").roles("ADMIN"))
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/ratings"));

        org.junit.jupiter.api.Assertions.assertEquals(0, studentRatingRepository.count());
    }

    @Test
    void anonymousUsersCannotApproveOrDeleteRatings() throws Exception
    {
        StudentRating rating = new StudentRating();
        rating.setDisplayName("Ana");
        rating.setComment("Excellent conversation lessons.");
        rating.setRating(new BigDecimal("5.00"));
        rating.setTargetLanguage("ENGLISH");
        rating.setPublicationConsent(true);
        StudentRating savedRating = studentRatingRepository.save(rating);

        mockMvc.perform(post("/admin/ratings/{id}/toggle-approval", savedRating.getId())
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/login"));

        mockMvc.perform(post("/admin/ratings/{id}/delete", savedRating.getId())
                .with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/login"));

        StudentRating unchangedRating = studentRatingRepository.findById(savedRating.getId()).orElseThrow();
        org.junit.jupiter.api.Assertions.assertFalse(unchangedRating.isApproved());
        org.junit.jupiter.api.Assertions.assertEquals(1, studentRatingRepository.count());
    }

    @Test
    void unknownLevelReturnsNotFound() throws Exception
    {
        mockMvc.perform(get("/levels/not-a-level"))
            .andExpect(status().isNotFound());
    }

    @Test
    void knownLevelRendersLevelDetail() throws Exception
    {
        mockMvc.perform(get("/levels/basico").param("lang", "ENGLISH"))
            .andExpect(status().isOk())
            .andExpect(view().name("level-detail"))
            .andExpect(content().string(containsString("Nivel Básico")));
    }
}
