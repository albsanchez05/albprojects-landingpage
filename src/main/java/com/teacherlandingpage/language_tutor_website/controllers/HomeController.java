package com.teacherlandingpage.language_tutor_website.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import com.teacherlandingpage.language_tutor_website.config.StudentRatingPhotoCatalog;
import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import com.teacherlandingpage.language_tutor_website.repositories.LessonPackageRepository;
import com.teacherlandingpage.language_tutor_website.services.StudentRatingService;

import java.util.List;

@Controller
public class HomeController
{

    private final LessonPackageRepository lessonPackageRepository;
    private final StudentRatingService studentRatingService;
    private final StudentRatingPhotoCatalog studentRatingPhotoCatalog;

    // Constructor injection for LessonPackageRepository
    public HomeController(
        LessonPackageRepository lessonPackageRepository,
        StudentRatingService studentRatingService,
        StudentRatingPhotoCatalog studentRatingPhotoCatalog
    )
    {
        this.lessonPackageRepository = lessonPackageRepository;
        this.studentRatingService = studentRatingService;
        this.studentRatingPhotoCatalog = studentRatingPhotoCatalog;
    }

    @GetMapping( "/" )
    public String index() {
        return "index";
    }

    @GetMapping( "/learn-english" )
    public String learnEnglish( Model model )
    {
        addPackageData(model, "ENGLISH");
        model.addAttribute("targetLanguage", "ENGLISH");
        return "lessons";
    }

    @GetMapping( "/learn-spanish" )
    public String learnSpanish( Model model )
    {
        addPackageData(model, "SPANISH");
        model.addAttribute("targetLanguage", "SPANISH");
        return "lessons";
    }

    private void addPackageData(Model model, String targetLanguage)
    {
        model.addAttribute(
            "packages",
            lessonPackageRepository.findByTargetLanguageAndGroupClassOrderByIdAsc(targetLanguage, false)
        );
        model.addAttribute(
            "groupPackage",
            lessonPackageRepository.findFirstByTargetLanguageAndGroupClassOrderByIdAsc(targetLanguage, true)
        );
        List<StudentRating> studentRatings = studentRatingService.findPublishedFiveStarRatings(targetLanguage);
        studentRatings.forEach(rating ->
            rating.setPhotoPath(studentRatingPhotoCatalog.path(rating.getPhotoKey()))
        );
        model.addAttribute("studentRatings", studentRatings);
    }
}
