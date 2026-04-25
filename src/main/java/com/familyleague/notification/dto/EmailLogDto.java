package com.familyleague.notification.dto;

import com.familyleague.notification.entity.EmailEventType;
import com.familyleague.notification.entity.EmailStatus;

import java.time.LocalDateTime;

public record EmailLogDto(
        Long id,
        String recipientEmail,
        EmailEventType eventType,
        String subject,
        String bodySummary,
        EmailStatus status,
        String errorMessage,
        LocalDateTime sentAt,
        LocalDateTime createdAt
) {}
