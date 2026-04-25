package com.familyleague.user.dto;

import com.familyleague.auth.entity.Role;

import java.time.LocalDateTime;

public record UserProfileDto(
        Long id,
        String email,
        String fullName,
        Role role,
        LocalDateTime createdAt
) {}
