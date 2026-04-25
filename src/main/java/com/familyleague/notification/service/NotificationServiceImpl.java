package com.familyleague.notification.service;

import com.familyleague.notification.dto.BulkEmailRequest;
import com.familyleague.notification.entity.EmailEventType;
import com.familyleague.user.entity.User;
import com.familyleague.user.repository.UserRepository;
import com.familyleague.auth.entity.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailService emailService;
    private final UserRepository userRepository;

    @Override
    public void notifyAdminLeaderboardUpdated(Long seasonId) {
        List<User> admins = userRepository.findByRoleAndDeletedFalse(Role.ROLE_ADMIN);
        for (User admin : admins) {
            emailService.sendEmail(
                    admin.getEmail(),
                    "Leaderboard Updated — Season " + seasonId,
                    "The leaderboard for season " + seasonId
                            + " has been recalculated and is now up to date.",
                    EmailEventType.LEADERBOARD_UPDATED
            );
        }
        log.info("Leaderboard-updated notification sent to {} admin(s) for seasonId={}", admins.size(), seasonId);
    }

    @Override
    public void sendBulkEmail(BulkEmailRequest request) {
        for (String recipient : request.recipientEmails()) {
            emailService.sendEmail(
                    recipient,
                    request.subject(),
                    request.body(),
                    EmailEventType.BULK_ADMIN_COMMS
            );
        }
        log.info("Bulk email sent to {} recipients", request.recipientEmails().size());
    }
}
