package com.familyleague.league.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateSeasonRequest(
    @NotNull Long leagueId,
    @NotBlank String name
) {}
