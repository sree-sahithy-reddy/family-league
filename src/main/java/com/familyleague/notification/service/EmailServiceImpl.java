package com.familyleague.notification.service;

import com.familyleague.notification.entity.EmailEventType;
import com.familyleague.notification.entity.EmailLog;
import com.familyleague.notification.entity.EmailStatus;
import com.familyleague.notification.repository.EmailLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;

    @Override
    public void sendEmail(String to, String subject, String body, EmailEventType eventType) {
        String errorMsg = null;
        boolean success = false;

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            success = true;
            log.info("Email sent to={} eventType={}", to, eventType);
        } catch (MailException ex) {
            errorMsg = ex.getMessage();
            log.error("Failed to send email to={} eventType={}: {}", to, eventType, ex.getMessage());
        } finally {
            persistLog(to, subject, body, eventType, success, errorMsg);
        }
    }

    private void persistLog(String to, String subject, String body,
                             EmailEventType eventType, boolean success, String errorMsg) {
        try {
            emailLogRepository.save(EmailLog.builder()
                    .recipientEmail(to)
                    .eventType(eventType)
                    .subject(subject)
                    .bodySummary(body.length() > 500 ? body.substring(0, 500) : body)
                    .status(success ? EmailStatus.SENT : EmailStatus.FAILED)
                    .errorMessage(errorMsg)
                    .sentAt(success ? LocalDateTime.now() : null)
                    .build());
        } catch (Exception ex) {
            log.error("Failed to persist email log for recipient={}: {}", to, ex.getMessage());
        }
    }
}
