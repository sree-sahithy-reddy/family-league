package com.familyleague.leaderboard.repository;

import com.familyleague.leaderboard.entity.LeaderboardEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {

    Optional<LeaderboardEntry> findBySeasonIdAndUserIdAndDeletedFalse(
            Long seasonId, Long userId);

    Page<LeaderboardEntry> findBySeasonIdAndDeletedFalseOrderByRankAsc(
            Long seasonId, Pageable pageable);

    List<LeaderboardEntry> findBySeasonIdAndDeletedFalseOrderByTotalPointsDesc(
            Long seasonId);
}
