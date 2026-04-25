package com.familyleague.notification.service;

import com.familyleague.notification.dto.BulkEmailRequest;

public interface NotificationService {
    void notifyAdminLeaderboardUpdated(Long seasonId);
    void sendBulkEmail(BulkEmailRequest request);
}
