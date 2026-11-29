package com.teacherlandingpage.language_tutor_website.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SeoController {

    private final String siteUrl;

    public SeoController(@Value("${app.site-url:http://localhost:8080}") String siteUrl) {
        this.siteUrl = siteUrl.replaceAll("/+$", "");
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> robots() {
        return ResponseEntity.ok("""
                User-agent: *
                Allow: /
                Disallow: /admin
                Disallow: /admin-login
                Sitemap: %s/sitemap.xml
                """.formatted(siteUrl));
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> sitemap() {
        String[] paths = {
                "/", "/learn-english", "/learn-spanish", "/methodology",
                "/contact", "/levels/basico", "/levels/intermedio",
                "/levels/avanzado", "/levels/conversacional"
        };
        StringBuilder urls = new StringBuilder("""
                <?xml version="1.0" encoding="UTF-8"?>
                <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
                """);
        for (String path : paths) {
            urls.append("<url><loc>").append(siteUrl).append(path)
                    .append("</loc></url>");
        }
        urls.append("</urlset>");
        return ResponseEntity.ok(urls.toString());
    }
}
