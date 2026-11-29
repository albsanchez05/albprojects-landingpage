package com.teacherlandingpage.language_tutor_website.models;

import jakarta.persistence.*;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table( name = "lesson_packages" )
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LessonPackage
{
    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    private Long id;

    private String title;

    // "ENGLISH" OR "SPANISH"
    private String targetLanguage;

    // "basico", "intermedio", "avanzado", or "conversacional"
    private String levelCode;

    @Column(name = "group_class")
    private Boolean groupClass = false;

    @Column( length = 1000 )
    private String description;

    private BigDecimal hourlyRate;

    // Custom constructor without id
    public LessonPackage(
        String title,
        String targetLanguage,
        String levelCode,
        String description,
        BigDecimal hourlyRate
    )
    {
        this(title, targetLanguage, levelCode, description, hourlyRate, false);
    }

    public LessonPackage(
        String title,
        String targetLanguage,
        String levelCode,
        String description,
        BigDecimal hourlyRate,
        boolean groupClass
    )
    {
        this.title = title;
        this.targetLanguage = targetLanguage;
        this.levelCode = levelCode;
        this.groupClass = groupClass;
        this.description = description;
        this.hourlyRate = hourlyRate;
    }
}
