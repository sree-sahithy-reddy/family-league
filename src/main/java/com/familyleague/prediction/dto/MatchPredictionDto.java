package com.familyleague.prediction.dto;

import java.time.LocalDateTime;

public record MatchPredictionDto(
    Long id,
    Long matchId,
    Long userId,
    String userFullName,
    Long predictedWinnerId,
    String predictedWinnerName,
    Long predictedTossWinnerId,
    String predictedTossWinnerName,
    String predictedPlayerOfMatch,
    int pointsAwarded,
    LocalDateTime createdAt
) {}
