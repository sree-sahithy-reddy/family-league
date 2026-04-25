package com.familyleague.notification.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.notification.dto.BulkEmailRequest;
import com.familyleague.notification.dto.EmailLogDto;
import com.familyleague.notification.mapper.EmailLogMapper;
import com.familyleague.notification.repository.EmailLogRepository;
import com.familyleague.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Notifications", description = "Email notifications and logs")
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final EmailLogRepository emailLogRepository;
    private final EmailLogMapper emailLogMapper;

    @Operation(summary = "Send bulk email to a list of recipients")
    @PostMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> sendBulkEmail(
            @Valid @RequestBody BulkEmailRequest request) {
        notificationService.sendBulkEmail(request);
        return ResponseEntity.ok(ApiResponse.ok(null, "Bulk email queued for delivery"));
    }

    @Operation(summary = "Get paginated email logs")
    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<EmailLogDto>>> getEmailLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<EmailLogDto> logs = emailLogRepository.findAllByDeletedFalse(pageable)
                .map(emailLogMapper::toDto);
        return ResponseEntity.ok(ApiResponse.ok(logs));
    }
}
