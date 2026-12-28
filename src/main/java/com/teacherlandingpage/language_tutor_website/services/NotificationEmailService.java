package com.teacherlandingpage.language_tutor_website.services;

import com.teacherlandingpage.language_tutor_website.models.ContactInquiry;
import com.teacherlandingpage.language_tutor_website.models.StudentRating;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationEmailService
{
    private static final Logger logger = LoggerFactory.getLogger(NotificationEmailService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;
    private final String to;

    public NotificationEmailService(
        JavaMailSender mailSender,
        @Value("${app.mail.enabled:false}") boolean enabled,
        @Value("${app.mail.from:}") String from,
        @Value("${app.mail.to:}") String to
    )
    {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
        this.to = to;
    }

    public void notifyContactInquiry(ContactInquiry inquiry)
    {
        send(
            "New contact request from " + inquiry.getStudentName(),
            """
            A new contact request was submitted.

            Name: %s
            Email: %s
            Phone: %s
            Target language: %s
            Reason: %s

            Message:
            %s
            """.formatted(
                inquiry.getStudentName(),
                inquiry.getEmail(),
                inquiry.getPhoneNumber(),
                inquiry.getTargetLanguage(),
                inquiry.getInquiryReason(),
                inquiry.getMessage()
            ),
            inquiry.getEmail()
        );
    }

    public void notifyStudentRating(StudentRating rating)
    {
        send(
            "New student review from " + rating.getDisplayName(),
            """
            A new student review was submitted and is awaiting moderation.

            Display name: %s
            Rating: %s
            Target language: %s
            Publication consent: %s

            Review:
            %s
            """.formatted(
                rating.getDisplayName(),
                rating.getRating(),
                rating.getTargetLanguage(),
                rating.isPublicationConsent() ? "Yes" : "No",
                rating.getComment()
            ),
            null
        );
    }

    private void send(String subject, String body, String replyTo)
    {
        if (!enabled) {
            logger.debug("Email notifications are disabled; skipped notification: {}", subject);
            return;
        }
        if (from.isBlank() || to.isBlank()) {
            logger.error("Email notification skipped because MAIL_FROM or MAIL_TO is not configured");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        if (replyTo != null && !replyTo.isBlank()) {
            message.setReplyTo(replyTo);
        }

        try {
            mailSender.send(message);
            logger.info("Email notification sent: {}", subject);
        } catch (MailException exception) {
            logger.error("Email notification failed for subject '{}'", subject, exception);
        }
    }
}
