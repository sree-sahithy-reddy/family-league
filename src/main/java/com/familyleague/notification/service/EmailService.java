package com.familyleague.notification.service;

import com.familyleague.notification.entity.EmailEventType;

public interface EmailService {
    void sendEmail(String to, String subject, String body, EmailEventType eventType);
}
