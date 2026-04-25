package com.familyleague.prediction.dto;

import java.time.LocalDateTime;

public record LeaguePredictionDto(
    Long id,
    Long seasonId,
    Long userId,
    String userFullName,
    String teamRankings,
    int pointsAwarded,
    LocalDateTime createdAt
) {}
