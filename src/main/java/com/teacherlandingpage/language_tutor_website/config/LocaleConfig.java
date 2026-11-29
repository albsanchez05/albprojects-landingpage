package com.teacherlandingpage.language_tutor_website.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

@Component
public class LocaleConfig implements WebMvcConfigurer
{
    private final HandlerInterceptor localeInterceptor = new HandlerInterceptor()
    {
        @Override
        public boolean preHandle(
            HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            Object handler
        )
        {
            LocaleContextHolder.setLocale(resolveLocale(request));
            return true;
        }

        @Override
        public void afterCompletion(
            HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            Object handler,
            Exception exception
        )
        {
            LocaleContextHolder.resetLocaleContext();
        }
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry)
    {
        registry.addInterceptor(localeInterceptor);
    }

    private Locale resolveLocale(HttpServletRequest request)
    {
        String language = request.getParameter("lang");
        if ("ENGLISH".equalsIgnoreCase(language)) {
            return Locale.forLanguageTag("es");
        }
        if ("SPANISH".equalsIgnoreCase(language)) {
            return Locale.ENGLISH;
        }
        if (request.getRequestURI().endsWith("/learn-english")) {
            return Locale.forLanguageTag("es");
        }
        return Locale.ENGLISH;
    }
}
