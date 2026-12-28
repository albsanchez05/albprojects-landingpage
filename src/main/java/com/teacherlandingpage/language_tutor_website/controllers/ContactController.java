package com.teacherlandingpage.language_tutor_website.controllers;

import com.teacherlandingpage.language_tutor_website.models.ContactInquiry;
import com.teacherlandingpage.language_tutor_website.repositories.ContactInquiryRepository;
import com.teacherlandingpage.language_tutor_website.services.NotificationEmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;

@Controller
public class ContactController {

    private final ContactInquiryRepository contactInquiryRepository;
    private final NotificationEmailService notificationEmailService;
    private final int retentionDays;

    public ContactController(
            ContactInquiryRepository contactInquiryRepository,
            NotificationEmailService notificationEmailService,
            @Value("${app.inquiries.retention-days:365}") int retentionDays
    ) {
        this.contactInquiryRepository = contactInquiryRepository;
        this.notificationEmailService = notificationEmailService;
        this.retentionDays = retentionDays;
    }

    @InitBinder("inquiry")
    void trimInquiryFields(WebDataBinder binder)
    {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/contact")
    public String showContactForm(
            @RequestParam(name = "lang", required = false, defaultValue = "ENGLISH") String lang,
            @RequestParam(name = "reason", required = false, defaultValue = "Contactar") String reason,
            Model model
    ) {
        // Safe normalization of the lang parameter
        String targetLang = (lang != null && lang.equalsIgnoreCase("SPANISH")) ? "SPANISH" : "ENGLISH";
        boolean isEnglishCourse = "ENGLISH".equalsIgnoreCase(targetLang);

        // If the model doesn't already contain a ContactInquiry, create a new one
        if (!model.containsAttribute("inquiry")) {
            ContactInquiry inquiry = new ContactInquiry();
            inquiry.setTargetLanguage(targetLang);
            inquiry.setInquiryReason(reason != null ? reason : "Contactar");
            model.addAttribute("inquiry", inquiry);
        }

        // Language and navigation attributes
        model.addAttribute("targetLanguage", targetLang);
        model.addAttribute("isEnglishCourse", isEnglishCourse);
        model.addAttribute("retentionDays", retentionDays);

        return "contact";
    }

    @PostMapping("/contact")
    public String processContactForm(
            @Valid @ModelAttribute("inquiry") ContactInquiry inquiry,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        // Fallback to English if the target language is not set or invalid
        String targetLang = (inquiry.getTargetLanguage() != null && inquiry.getTargetLanguage().equalsIgnoreCase("SPANISH")) ? "SPANISH" : "ENGLISH";
        inquiry.setTargetLanguage(targetLang);

        if (inquiry.getWebsite() != null && !inquiry.getWebsite().isBlank()) {
            bindingResult.reject("spam", "Unable to process this request / No se pudo procesar la solicitud");
        }

        // If the reason is not set, default to "Contactar"
        if (inquiry.getInquiryReason() == null || inquiry.getInquiryReason().isBlank()) {
            inquiry.setInquiryReason("Contactar");
        }

        // If there are validation errors, redirect back to the form with error messages
        if (bindingResult.hasErrors()) {
            return showContactForm(targetLang, inquiry.getInquiryReason(), model);
        }

        // Save the inquiry to the database
        contactInquiryRepository.save(inquiry);
        notificationEmailService.notifyContactInquiry(inquiry);

        boolean isEnglishCourse = "ENGLISH".equalsIgnoreCase(targetLang);
        String successMessage = isEnglishCourse ?
                "¡Gracias! Tu mensaje ha sido enviado exitosamente. Me pondré en contacto contigo pronto." :
                "Thank you! Your message has been sent successfully. I will get back to you shortly.";
        redirectAttributes.addFlashAttribute("successMessage", successMessage);

        return "redirect:/contact?lang=" + targetLang;
    }
}