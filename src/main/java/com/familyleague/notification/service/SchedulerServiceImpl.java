package com.familyleague.notification.service;

import com.familyleague.league.entity.Season;
import com.familyleague.league.entity.SeasonStatus;
import com.familyleague.league.repository.SeasonRepository;
import com.familyleague.match.entity.Match;
import com.familyleague.match.repository.MatchRepository;
import com.familyleague.notification.entity.EmailEventType;
import com.familyleague.user.entity.User;
import com.familyleague.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerServiceImpl implements SchedulerService {

    private final MatchRepository matchRepository;
    private final SeasonRepository seasonRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Override
    @Scheduled(cron = "${app.scheduler.pre-match-reminder-cron}")
    public void sendPreMatchReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAhead = now.plusHours(1);

        List<Match> upcomingLocks = matchRepository
                .findMatchesWithLockTimeBetween(now, oneHourAhead);

        if (upcomingLocks.isEmpty()) {
            return;
        }

        List<User> activeUsers = userRepository.findAllByDeletedFalse();
        for (Match match : upcomingLocks) {
            for (User user : activeUsers) {
                emailService.sendEmail(
                        user.getEmail(),
                        "Reminder: Prediction window closing soon — " + match.getHomeTeam().getName()
                                + " vs " + match.getAwayTeam().getName(),
                        "The prediction window for " + match.getHomeTeam().getName()
                                + " vs " + match.getAwayTeam().getName()
                                + " closes at " + match.getLockTime()
                                + ". Submit your prediction now!",
                        EmailEventType.PRE_MATCH_REMINDER
                );
            }
        }

        log.info("Pre-match reminders sent for {} match(es) to {} user(s)",
                upcomingLocks.size(), activeUsers.size());
    }

    @Override
    @Scheduled(cron = "${app.scheduler.league-lock-check-cron}")
    public void checkAndLockLeaguePredictions() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime fifteenMinutesAhead = now.plusMinutes(15);

        List<Season> activeSeasons = seasonRepository
                .findByStatusAndDeletedFalse(SeasonStatus.ACTIVE);

        for (Season season : activeSeasons) {
            if (season.getLeaguePredictionLockTime() != null
                    && season.getLeaguePredictionLockTime().isAfter(now)
                    && season.getLeaguePredictionLockTime().isBefore(fifteenMinutesAhead)) {

                List<User> activeUsers = userRepository.findAllByDeletedFalse();
                for (User user : activeUsers) {
                    emailService.sendEmail(
                            user.getEmail(),
                            "League Prediction window closing soon — " + season.getName(),
                            "The league-level prediction window for season '"
                                    + season.getName() + "' closes at "
                                    + season.getLeaguePredictionLockTime()
                                    + ". Submit your team rankings now!",
                            EmailEventType.LEAGUE_LOCK_WARNING
                    );
                }

                log.info("League lock warning sent to {} user(s) for seasonId={}",
                        activeUsers.size(), season.getId());
            }
        }
    }
}
