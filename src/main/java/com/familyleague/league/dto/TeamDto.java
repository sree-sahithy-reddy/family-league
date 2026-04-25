package com.familyleague.league.dto;

import java.time.LocalDateTime;

public record TeamDto(
    Long id,
    String name,
    String shortName,
    String logoUrl,
    LocalDateTime createdAt
) {}
