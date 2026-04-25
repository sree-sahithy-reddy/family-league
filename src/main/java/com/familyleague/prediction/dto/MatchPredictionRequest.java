package com.familyleague.prediction.dto;

import jakarta.validation.constraints.NotNull;

public record MatchPredictionRequest(
    @NotNull Long matchId,
    Long predictedWinnerId,
    Long predictedTossWinnerId,
    String predictedPlayerOfMatch
) {}
