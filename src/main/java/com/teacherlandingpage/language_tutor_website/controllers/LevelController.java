package com.teacherlandingpage.language_tutor_website.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
public class LevelController {

    @GetMapping("/levels/{levelCode}")
    public String showLevelDetail(
            @PathVariable("levelCode") String levelCode,
            @RequestParam(name = "lang", required = false, defaultValue = "ENGLISH") String lang,
            Model model
    ) {
        String targetLang = (lang != null && lang.equalsIgnoreCase("SPANISH")) ? "SPANISH" : "ENGLISH";
        boolean isEnglishCourse = "ENGLISH".equalsIgnoreCase(targetLang);

        String normalizedCode = (levelCode != null) ? levelCode.toLowerCase().trim() : "";
        if (!Set.of("basico", "intermedio", "avanzado", "conversacional").contains(normalizedCode)) {
            throw new ResponseStatusException(NOT_FOUND, "Unknown lesson level");
        }

        model.addAttribute("levelCode", normalizedCode);
        model.addAttribute("targetLanguage", targetLang);
        model.addAttribute("isEnglishCourse", isEnglishCourse);
        model.addAttribute("navBack", isEnglishCourse ? "Volver a Clases" : "Back to Lessons");

        return "level-detail";
    }
}