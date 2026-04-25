package com.familyleague.result.dto;

import java.time.LocalDateTime;

public record MatchResultDto(
    Long id,
    Long matchId,
    Long winnerTeamId,
    String winnerTeamName,
    Long tossWinnerTeamId,
    String tossWinnerTeamName,
    String playerOfMatch,
    boolean isTie,
    LocalDateTime publishedAt,
    LocalDateTime createdAt
) {}
