package com.teacherlandingpage.language_tutor_website.controllers;

import com.teacherlandingpage.language_tutor_website.config.StudentRatingPhotoCatalog;
import com.teacherlandingpage.language_tutor_website.models.StudentRatingSubmission;
import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import com.teacherlandingpage.language_tutor_website.services.StudentRatingService;
import com.teacherlandingpage.language_tutor_website.services.NotificationEmailService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;

@Controller
@RequestMapping("/rate")
public class StudentRatingController
{
    private final StudentRatingService studentRatingService;
    private final StudentRatingPhotoCatalog photoCatalog;
    private final NotificationEmailService notificationEmailService;

    public StudentRatingController(
        StudentRatingService studentRatingService,
        StudentRatingPhotoCatalog photoCatalog,
        NotificationEmailService notificationEmailService
    )
    {
        this.studentRatingService = studentRatingService;
        this.photoCatalog = photoCatalog;
        this.notificationEmailService = notificationEmailService;
    }

    @InitBinder("submission")
    void trimSubmissionFields(WebDataBinder binder)
    {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping
    public String showForm(
        @RequestParam(name = "lang", required = false, defaultValue = "ENGLISH") String lang,
        @RequestParam(name = "submitted", defaultValue = "false") boolean submitted,
        Model model
    )
    {
        String targetLanguage = normalizeTargetLanguage(lang);
        if (!model.containsAttribute("submission")) {
            model.addAttribute("submission", newSubmission(targetLanguage));
        }
        addCommonModel(model, targetLanguage);
        model.addAttribute("submitted", submitted);
        return "student-rating";
    }

    @PostMapping
    public String submit(
        @Valid @ModelAttribute("submission") StudentRatingSubmission submission,
        BindingResult bindingResult,
        Model model,
        RedirectAttributes redirectAttributes
    )
    {
        String targetLanguage = normalizeTargetLanguage(submission.getTargetLanguage());
        submission.setTargetLanguage(targetLanguage);

        if (submission.getWebsite() != null && !submission.getWebsite().isBlank()) {
            bindingResult.reject("spam", "Unable to process this request / No se pudo procesar la solicitud");
        }
        if (!photoCatalog.isAllowed(submission.getPhotoKey())) {
            bindingResult.rejectValue(
                "photoKey",
                "invalid.photoKey",
                "Please select an approved generic photo / Selecciona una foto genérica aprobada"
            );
        }

        if (bindingResult.hasErrors()) {
            addCommonModel(model, targetLanguage);
            model.addAttribute("submitted", false);
            return "student-rating";
        }

        StudentRating savedRating = studentRatingService.submit(submission);
        notificationEmailService.notifyStudentRating(savedRating);
        redirectAttributes.addAttribute("lang", targetLanguage);
        redirectAttributes.addAttribute("submitted", true);
        return "redirect:/rate";
    }

    private StudentRatingSubmission newSubmission(String targetLanguage)
    {
        StudentRatingSubmission submission = new StudentRatingSubmission();
        submission.setTargetLanguage(targetLanguage);
        submission.setRating(new java.math.BigDecimal("5.00"));
        submission.setPhotoKey("female-afro-hair-style-funk-svgrepo-com");
        return submission;
    }

    private void addCommonModel(Model model, String targetLanguage)
    {
        boolean isEnglishCourse = "ENGLISH".equals(targetLanguage);
        model.addAttribute("targetLanguage", targetLanguage);
        model.addAttribute("isEnglishCourse", isEnglishCourse);
        model.addAttribute("photoOptions", photoCatalog.options());
    }

    private String normalizeTargetLanguage(String language)
    {
        return language != null && language.equalsIgnoreCase("SPANISH") ? "SPANISH" : "ENGLISH";
    }
}
