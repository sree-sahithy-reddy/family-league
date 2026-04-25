package com.familyleague.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BulkEmailRequest(
        @NotEmpty List<String> recipientEmails,
        @NotBlank String subject,
        @NotBlank String body
) {}
