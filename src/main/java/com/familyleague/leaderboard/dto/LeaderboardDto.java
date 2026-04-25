package com.familyleague.leaderboard.dto;

import java.time.LocalDateTime;

public record LeaderboardDto(
    Long id,
    Long seasonId,
    Long userId,
    String userFullName,
    int totalPoints,
    Integer rank,
    LocalDateTime updatedAt
) {}
