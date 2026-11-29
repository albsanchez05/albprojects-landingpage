package com.teacherlandingpage.language_tutor_website.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "contact_inquiries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactInquiry
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Please enter your name / Por favor ingresa tu nombre")
    @Size(min = 2, max = 100, message = "Student name must be between 2 and 100 characters / El nombre del estudiante debe tener entre 2 y 100 caracteres")
    private String studentName;

    @NotBlank(message = "Please enter your email address / Por favor ingresa tu correo")
    @Email(message = "Please enter a valid email address / Ingresa un correo válido")
    @Size(max = 254, message = "Email address is too long / El correo es demasiado largo")
    @Column(length = 254)
    private String email;

    @NotBlank(message = "Target language is required / El idioma objetivo es obligatorio")
    @Pattern(regexp = "ENGLISH|SPANISH", message = "Please select a valid language / Selecciona un idioma válido")
    @Column(length = 20)
    private String targetLanguage; // "ENGLISH" OR "SPANISH"

    @NotBlank(message = "Please enter your mobile/phone number / Por favor ingresa tu número de teléfono")
    @Pattern(
        regexp = "^(?=(?:.*\\d){7,})[0-9+ \\-()]+$",
        message = "Please enter a valid phone number / Ingresa un teléfono válido"
    )
    @Size(max = 30, message = "Phone number is too long / El teléfono es demasiado largo")
    @Column(length = 30)
    private String phoneNumber;

    @NotBlank(message = "Please enter a short message / Por favor ingresa un mensaje corto")
    @Size(min = 10, max = 2000, message = "Message must be between 10 and 2000 characters / El mensaje debe tener entre 10 y 2000 caracteres")
    @Column(length = 2000)
    private String message;

    // Which button the user clicked
    @Column(name = "inquiry_reason", length = 100)
    @Size(max = 100, message = "Inquiry reason is too long / El motivo es demasiado largo")
    private String inquiryReason;

    @Column(name = "privacy_consent", nullable = false)
    @AssertTrue(message = "Please accept the privacy notice / Acepta el aviso de privacidad")
    private boolean privacyConsent;

    @Column(name = "privacy_consent_at")
    private LocalDateTime privacyConsentAt;

    @Column( nullable = false, updatable = false )
    private LocalDateTime createAt;

    @Transient
    private String website;

    // Automatically set createAt before persisting
    @PrePersist
    private void onCreate()
    {
        createAt = LocalDateTime.now();
        if (privacyConsent) {
            privacyConsentAt = createAt;
        }
    }

    // Custom constructor without id and createAt
    public ContactInquiry(String studentName, String email, String targetLanguage, String phoneNumber, String message)
    {
        this.studentName = studentName;
        this.email = email;
        this.targetLanguage = targetLanguage;
        this.phoneNumber = phoneNumber;
        this.message = message;
    }
}
