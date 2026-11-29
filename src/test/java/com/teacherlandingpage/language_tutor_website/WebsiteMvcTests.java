package com.teacherlandingpage.language_tutor_website;

import com.teacherlandingpage.language_tutor_website.models.ContactInquiry;
import com.teacherlandingpage.language_tutor_website.models.LessonPackage;
import com.teacherlandingpage.language_tutor_website.repositories.ContactInquiryRepository;
import com.teacherlandingpage.language_tutor_website.repositories.LessonPackageRepository;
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

    @BeforeEach
    void clearRepositories()
    {
        contactInquiryRepository.deleteAll();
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
            .andExpect(content().string(containsString("Tu Nombre")));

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
