package com.familyleague.leaderboard.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.familyleague.leaderboard.dto.LeaderboardDto;

import java.util.concurrent.CompletableFuture;

public interface LeaderboardService {
    CompletableFuture<Void> recalculateLeaderboard(Long seasonId);
    Page<LeaderboardDto> getLeaderboard(Long seasonId, Pageable pageable);
}
