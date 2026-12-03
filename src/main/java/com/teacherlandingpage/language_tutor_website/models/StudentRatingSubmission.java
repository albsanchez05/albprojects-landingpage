package com.teacherlandingpage.language_tutor_website.models;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class StudentRatingSubmission
{
    @NotBlank(message = "Please enter a display name / Por favor ingresa un nombre visible")
    @Size(max = 100, message = "Display name is too long / El nombre visible es demasiado largo")
    private String displayName;

    @NotBlank(message = "Please enter the testimonial / Por favor ingresa el testimonio")
    @Size(min = 10, max = 1000, message = "The testimonial must be between 10 and 1000 characters / El testimonio debe tener entre 10 y 1000 caracteres")
    private String comment;

    @DecimalMin(value = "0.00", message = "Rating must be between 0.00 and 5.00 / La valoración debe estar entre 0.00 y 5.00")
    @DecimalMax(value = "5.00", message = "Rating must be between 0.00 and 5.00 / La valoración debe estar entre 0.00 y 5.00")
    @Digits(integer = 1, fraction = 2, message = "Rating must have at most two decimal places / La valoración debe tener como máximo dos decimales")
    private BigDecimal rating;

    @NotBlank(message = "Target language is required / El idioma objetivo es obligatorio")
    @Pattern(regexp = "ENGLISH|SPANISH", message = "Please select a valid language / Selecciona un idioma válido")
    private String targetLanguage;

    @Size(max = 50, message = "Photo selection is invalid / La selección de foto no es válida")
    private String photoKey;

    @AssertTrue(message = "Publication consent is required / Se requiere consentimiento de publicación")
    private boolean publicationConsent;

    private String website;
}
