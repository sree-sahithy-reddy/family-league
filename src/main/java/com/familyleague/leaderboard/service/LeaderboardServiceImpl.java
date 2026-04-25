package com.familyleague.leaderboard.service;

import com.familyleague.leaderboard.dto.LeaderboardDto;
import com.familyleague.leaderboard.entity.LeaderboardEntry;
import com.familyleague.leaderboard.mapper.LeaderboardMapper;
import com.familyleague.leaderboard.repository.LeaderboardRepository;
import com.familyleague.league.repository.SeasonRepository;
import com.familyleague.prediction.repository.MatchPredictionRepository;
import com.familyleague.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final SeasonRepository seasonRepository;
    private final UserRepository userRepository;
    private final LeaderboardMapper leaderboardMapper;
    private final ApplicationContext applicationContext;

    @Override
    @Async("asyncExecutor")
    public CompletableFuture<Void> recalculateLeaderboard(Long seasonId) {
        log.info("Leaderboard recalculation started for seasonId={}", seasonId);

        List<Object[]> pointsTotals =
                matchPredictionRepository.sumPointsBySeasonId(seasonId);

        for (Object[] row : pointsTotals) {
            Long userId = (Long) row[0];
            int totalPoints = ((Number) row[1]).intValue();

            LeaderboardEntry entry = leaderboardRepository
                    .findBySeasonIdAndUserIdAndDeletedFalse(seasonId, userId)
                    .orElse(LeaderboardEntry.builder()
                            .season(seasonRepository.getReferenceById(seasonId))
                            .user(userRepository.getReferenceById(userId))
                            .build());

            entry.setTotalPoints(totalPoints);
            leaderboardRepository.save(entry);
        }

        assignRanks(seasonId);
        log.info("Leaderboard recalculation complete for seasonId={}", seasonId);

        // Notify admin — call via context to avoid circular dependency
        getNotificationService().notifyAdminLeaderboardUpdated(seasonId);

        return CompletableFuture.completedFuture(null);
    }

    @Override
    public Page<LeaderboardDto> getLeaderboard(Long seasonId, Pageable pageable) {
        return leaderboardRepository
                .findBySeasonIdAndDeletedFalseOrderByRankAsc(seasonId, pageable)
                .map(leaderboardMapper::toDto);
    }

    private void assignRanks(Long seasonId) {
        List<LeaderboardEntry> entries = leaderboardRepository
                .findBySeasonIdAndDeletedFalseOrderByTotalPointsDesc(seasonId);
        int rank = 1;
        for (LeaderboardEntry entry : entries) {
            entry.setRank(rank++);
            leaderboardRepository.save(entry);
        }
    }

    // Late-bind to avoid circular dependency: LeaderboardService ← ResultService
    // ← LeaderboardService ← NotificationService
    private com.familyleague.notification.service.NotificationService getNotificationService() {
        return applicationContext.getBean(
                com.familyleague.notification.service.NotificationService.class);
    }
}
