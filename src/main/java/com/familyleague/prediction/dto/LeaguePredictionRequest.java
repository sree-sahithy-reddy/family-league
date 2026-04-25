package com.familyleague.prediction.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record LeaguePredictionRequest(
    @NotNull Long seasonId,
    @NotNull Map<Integer, Long> teamRankings
) {}
