package com.familyleague.result.dto;

import jakarta.validation.constraints.NotNull;

public record PublishResultRequest(
    @NotNull Long matchId,
    Long winnerTeamId,
    Long tossWinnerTeamId,
    String playerOfMatch,
    boolean isTie
) {}
