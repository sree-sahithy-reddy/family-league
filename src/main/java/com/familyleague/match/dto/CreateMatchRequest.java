package com.familyleague.match.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateMatchRequest(
    @NotNull Long seasonId,
    @NotNull Long homeTeamId,
    @NotNull Long awayTeamId,
    @NotNull @Future LocalDateTime startTime,
    String venue,
    Integer matchNumber
) {}
