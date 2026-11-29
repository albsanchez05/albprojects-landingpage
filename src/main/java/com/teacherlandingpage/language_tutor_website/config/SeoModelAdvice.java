package com.teacherlandingpage.language_tutor_website.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SeoModelAdvice {

    private final String siteUrl;

    public SeoModelAdvice(@Value("${app.site-url:http://localhost:8080}") String siteUrl) {
        this.siteUrl = siteUrl.replaceAll("/+$", "");
    }

    @ModelAttribute("siteUrl")
    public String siteUrl() {
        return siteUrl;
    }
}
