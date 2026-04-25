package com.familyleague.match.dto;

import com.familyleague.league.dto.TeamDto;

import java.time.LocalDateTime;

public record MatchDto(
    Long id,
    Long seasonId,
    String seasonName,
    TeamDto homeTeam,
    TeamDto awayTeam,
    LocalDateTime startTime,
    LocalDateTime lockTime,
    String venue,
    Integer matchNumber,
    boolean predictionOpen,
    LocalDateTime createdAt
) {}
