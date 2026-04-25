package com.familyleague.leaderboard.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.leaderboard.dto.LeaderboardDto;
import com.familyleague.leaderboard.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Leaderboard", description = "Season leaderboard and rankings")
@RestController
@RequestMapping("/api/v1/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @Operation(summary = "Get leaderboard for a season")
    @GetMapping("/season/{seasonId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<Page<LeaderboardDto>>> getLeaderboard(
            @PathVariable Long seasonId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("rank").ascending());
        return ResponseEntity.ok(
                ApiResponse.ok(leaderboardService.getLeaderboard(seasonId, pageable)));
    }
}
