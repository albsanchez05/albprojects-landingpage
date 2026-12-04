package com.teacherlandingpage.language_tutor_website.controllers;

import com.teacherlandingpage.language_tutor_website.config.StudentRatingPhotoCatalog;
import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import com.teacherlandingpage.language_tutor_website.repositories.ContactInquiryRepository;
import com.teacherlandingpage.language_tutor_website.repositories.StudentRatingRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
@RequestMapping("/admin")
public class AdminController
{
    private final ContactInquiryRepository contactInquiryRepository;
    private final StudentRatingRepository studentRatingRepository;
    private final StudentRatingPhotoCatalog studentRatingPhotoCatalog;

    public AdminController(
        ContactInquiryRepository contactInquiryRepository,
        StudentRatingRepository studentRatingRepository,
        StudentRatingPhotoCatalog studentRatingPhotoCatalog
    )
    {
        this.contactInquiryRepository = contactInquiryRepository;
        this.studentRatingRepository = studentRatingRepository;
        this.studentRatingPhotoCatalog = studentRatingPhotoCatalog;
    }

    @GetMapping("/login")
    public String login()
    {
        return "admin-login";
    }

    @GetMapping("/inquiries")
    public String viewInquiries( Model model )
    {
        model.addAttribute("inquiries", contactInquiryRepository.findAllByOrderByCreateAtDesc());
        model.addAttribute( "totalInquiries", contactInquiryRepository.count() );
        return "admin-inquiries";
    }

    @PostMapping("/inquiries/{id}/delete")
    public String deleteInquiry(@PathVariable Long id)
    {
        contactInquiryRepository.deleteById(id);
        return "redirect:/admin/inquiries";
    }

    @GetMapping("/ratings")
    public String viewRatings(Model model)
    {
        model.addAttribute("ratings", findRatingsForAdmin());
        model.addAttribute("totalRatings", studentRatingRepository.count());
        model.addAttribute("studentRating", newRating());
        model.addAttribute("photoOptions", studentRatingPhotoCatalog.options());
        return "admin-ratings";
    }

    @PostMapping("/ratings")
    public String createRating(
        @Valid @ModelAttribute("studentRating") StudentRating rating,
        BindingResult bindingResult,
        Model model
    )
    {
        validatePhotoKey(rating, bindingResult);
        if (bindingResult.hasErrors()) {
            addRatingListModel(model);
            return "admin-ratings";
        }

        rating.setPhotoKey(normalizePhotoKey(rating.getPhotoKey()));
        studentRatingRepository.save(rating);
        return "redirect:/admin/ratings";
    }

    @GetMapping("/ratings/{id}/edit")
    public String editRating(@PathVariable Long id, Model model)
    {
        model.addAttribute("studentRating", findRating(id));
        model.addAttribute("photoOptions", studentRatingPhotoCatalog.options());
        return "admin-rating-edit";
    }

    @PostMapping("/ratings/{id}")
    public String updateRating(
        @PathVariable Long id,
        @Valid @ModelAttribute("studentRating") StudentRating submittedRating,
        BindingResult bindingResult,
        Model model
    )
    {
        StudentRating existingRating = findRating(id);
        validatePhotoKey(submittedRating, bindingResult);
        if (bindingResult.hasErrors()) {
            submittedRating.setId(id);
            model.addAttribute("studentRating", submittedRating);
            model.addAttribute("photoOptions", studentRatingPhotoCatalog.options());
            return "admin-rating-edit";
        }

        existingRating.setDisplayName(submittedRating.getDisplayName());
        existingRating.setComment(submittedRating.getComment());
        existingRating.setRating(submittedRating.getRating());
        existingRating.setTargetLanguage(submittedRating.getTargetLanguage());
        existingRating.setPhotoKey(normalizePhotoKey(submittedRating.getPhotoKey()));
        existingRating.setPublicationConsent(submittedRating.isPublicationConsent());
        studentRatingRepository.save(existingRating);
        return "redirect:/admin/ratings";
    }

    @PostMapping("/ratings/{id}/toggle-approval")
    public String toggleRatingApproval(@PathVariable Long id)
    {
        StudentRating rating = findRating(id);
        rating.setApproved(!rating.isApproved());
        studentRatingRepository.save(rating);
        return "redirect:/admin/ratings";
    }

    @PostMapping("/ratings/{id}/delete")
    public String deleteRating(@PathVariable Long id)
    {
        studentRatingRepository.deleteById(id);
        return "redirect:/admin/ratings";
    }

    private StudentRating newRating()
    {
        StudentRating rating = new StudentRating();
        rating.setRating(new BigDecimal("5.00"));
        rating.setTargetLanguage("ENGLISH");
        rating.setPhotoKey("female-afro-hair-style-funk-svgrepo-com");
        return rating;
    }

    private void addRatingListModel(Model model)
    {
        model.addAttribute("ratings", findRatingsForAdmin());
        model.addAttribute("totalRatings", studentRatingRepository.count());
        model.addAttribute("photoOptions", studentRatingPhotoCatalog.options());
    }

    private List<StudentRating> findRatingsForAdmin()
    {
        List<StudentRating> ratings = studentRatingRepository.findAllByOrderByCreatedAtDesc();
        ratings.forEach(rating ->
            rating.setPhotoPath(studentRatingPhotoCatalog.path(rating.getPhotoKey()))
        );
        return ratings;
    }

    private void validatePhotoKey(StudentRating rating, BindingResult bindingResult)
    {
        if (!studentRatingPhotoCatalog.isAllowed(rating.getPhotoKey())) {
            bindingResult.rejectValue(
                "photoKey",
                "invalid.photoKey",
                "Please select an approved generic photo / Selecciona una foto genérica aprobada"
            );
        }
    }

    private String normalizePhotoKey(String photoKey)
    {
        return photoKey == null || photoKey.isBlank()
            ? "female-afro-hair-style-funk-svgrepo-com"
            : photoKey;
    }

    private StudentRating findRating(Long id)
    {
        return studentRatingRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Rating not found"));
    }
}
