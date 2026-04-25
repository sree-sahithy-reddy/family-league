package com.familyleague.league.dto;

import java.time.LocalDateTime;

public record LeagueDto(
    Long id,
    String name,
    String description,
    LocalDateTime createdAt
) {}
