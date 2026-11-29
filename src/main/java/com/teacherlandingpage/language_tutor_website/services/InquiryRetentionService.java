package com.teacherlandingpage.language_tutor_website.services;

import com.teacherlandingpage.language_tutor_website.repositories.ContactInquiryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class InquiryRetentionService
{
    private final ContactInquiryRepository contactInquiryRepository;
    private final int retentionDays;

    public InquiryRetentionService(
        ContactInquiryRepository contactInquiryRepository,
        @Value("${app.inquiries.retention-days:365}") int retentionDays
    )
    {
        if (retentionDays < 1) {
            throw new IllegalArgumentException("Inquiry retention must be at least one day");
        }
        this.contactInquiryRepository = contactInquiryRepository;
        this.retentionDays = retentionDays;
    }

    @Scheduled(cron = "${app.inquiries.retention-cron:0 0 3 * * *}")
    @Transactional
    public void deleteExpiredInquiries()
    {
        contactInquiryRepository.deleteByCreateAtBefore(
            LocalDateTime.now().minusDays(retentionDays)
        );
    }
}
