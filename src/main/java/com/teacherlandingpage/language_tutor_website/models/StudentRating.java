package com.teacherlandingpage.language_tutor_website.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_ratings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentRating
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Please enter a display name / Por favor ingresa un nombre visible")
    @Size(max = 100, message = "Display name is too long / El nombre visible es demasiado largo")
    @Column(name = "display_name", length = 100, nullable = false)
    private String displayName;

    @NotBlank(message = "Please enter the testimonial / Por favor ingresa el testimonio")
    @Size(min = 10, max = 1000, message = "The testimonial must be between 10 and 1000 characters / El testimonio debe tener entre 10 y 1000 caracteres")
    @Column(length = 1000, nullable = false)
    private String comment;

    @DecimalMin(value = "0.00", message = "Rating must be between 0.00 and 5.00 / La valoración debe estar entre 0.00 y 5.00")
    @DecimalMax(value = "5.00", message = "Rating must be between 0.00 and 5.00 / La valoración debe estar entre 0.00 y 5.00")
    @Digits(integer = 1, fraction = 2, message = "Rating must have at most two decimal places / La valoración debe tener como máximo dos decimales")
    @Column(nullable = false, precision = 3, scale = 2)
    private java.math.BigDecimal rating;

    @NotBlank(message = "Target language is required / El idioma objetivo es obligatorio")
    @Pattern(regexp = "ENGLISH|SPANISH", message = "Please select a valid language / Selecciona un idioma válido")
    @Column(name = "target_language", length = 20, nullable = false)
    private String targetLanguage;

    @Size(max = 50, message = "Photo selection is invalid / La selección de foto no es válida")
    @Column(name = "photo_key", length = 50)
    private String photoKey;

    @Transient
    private String photoPath;

    @Column(nullable = false)
    private boolean approved = false;

    @AssertTrue(message = "Publication consent is required / Se requiere consentimiento de publicación")
    @Column(name = "publication_consent", nullable = false)
    private boolean publicationConsent;

    @Column(name = "publication_consent_at")
    private LocalDateTime publicationConsentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    private void onCreate()
    {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        updatePublicationConsentTimestamp();
    }

    @PreUpdate
    private void onUpdate()
    {
        updatedAt = LocalDateTime.now();
        updatePublicationConsentTimestamp();
    }

    private void updatePublicationConsentTimestamp()
    {
        if (publicationConsent && publicationConsentAt == null) {
            publicationConsentAt = LocalDateTime.now();
        }
    }
}
