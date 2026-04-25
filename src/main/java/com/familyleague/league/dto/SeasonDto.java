package com.familyleague.league.dto;

import com.familyleague.league.entity.SeasonStatus;

import java.time.LocalDateTime;

public record SeasonDto(
    Long id,
    Long leagueId,
    String leagueName,
    String name,
    SeasonStatus status,
    LocalDateTime leaguePredictionLockTime,
    LocalDateTime firstMatchStartTime,
    LocalDateTime createdAt
) {}
