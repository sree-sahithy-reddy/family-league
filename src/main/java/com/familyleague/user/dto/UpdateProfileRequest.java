package com.familyleague.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank @Size(max = 100) String fullName,
        @Size(max = 50) String avatarName,
        @Size(max = 500) String profilePicUrl
) {}
