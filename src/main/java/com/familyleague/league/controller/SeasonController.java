package com.familyleague.league.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.league.dto.CreateSeasonRequest;
import com.familyleague.league.dto.SeasonDto;
import com.familyleague.league.service.SeasonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Season", description = "Season management")
@RestController
@RequestMapping("/api/v1/seasons")
@RequiredArgsConstructor
public class SeasonController {

    private final SeasonService seasonService;

    @Operation(summary = "Create a new season")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<SeasonDto>> createSeason(
            @Valid @RequestBody CreateSeasonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(seasonService.createSeason(request),
                        "Season created"));
    }

    @Operation(summary = "List seasons for a league")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/league/{leagueId}")
    public ResponseEntity<ApiResponse<Page<SeasonDto>>> getSeasonsByLeague(
            @PathVariable Long leagueId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                seasonService.getSeasonsByLeague(leagueId, pageable), "Seasons fetched"));
    }

    @Operation(summary = "Get season by ID")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SeasonDto>> getSeasonById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(seasonService.getSeasonById(id),
                "Season fetched"));
    }

    @Operation(summary = "Add a team to a season")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{seasonId}/teams/{teamId}")
    public ResponseEntity<ApiResponse<SeasonDto>> addTeam(
            @PathVariable Long seasonId, @PathVariable Long teamId) {
        return ResponseEntity.ok(ApiResponse.ok(
                seasonService.addTeamToSeason(seasonId, teamId), "Team added to season"));
    }

    @Operation(summary = "Remove a team from a season")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{seasonId}/teams/{teamId}")
    public ResponseEntity<ApiResponse<SeasonDto>> removeTeam(
            @PathVariable Long seasonId, @PathVariable Long teamId) {
        return ResponseEntity.ok(ApiResponse.ok(
                seasonService.removeTeamFromSeason(seasonId, teamId),
                "Team removed from season"));
    }

    @Operation(summary = "Activate a season")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<SeasonDto>> activateSeason(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(seasonService.activateSeason(id),
                "Season activated"));
    }

    @Operation(summary = "Close a season — makes it fully immutable")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/close")
    public ResponseEntity<ApiResponse<SeasonDto>> closeSeason(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(seasonService.closeSeason(id),
                "Season closed"));
    }

    @Operation(summary = "Soft-delete a season")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSeason(@PathVariable Long id) {
        seasonService.deleteSeason(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Season deleted"));
    }
}
