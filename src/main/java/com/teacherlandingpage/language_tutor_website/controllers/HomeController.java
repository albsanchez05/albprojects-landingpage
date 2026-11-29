package com.teacherlandingpage.language_tutor_website.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import com.teacherlandingpage.language_tutor_website.repositories.LessonPackageRepository;

@Controller
public class HomeController
{

    private final LessonPackageRepository lessonPackageRepository;

    // Constructor injection for LessonPackageRepository
    public HomeController(LessonPackageRepository lessonPackageRepository)
    {
        this.lessonPackageRepository = lessonPackageRepository;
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
    }
}
