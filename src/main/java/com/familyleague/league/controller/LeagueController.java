package com.familyleague.league.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.league.dto.CreateLeagueRequest;
import com.familyleague.league.dto.LeagueDto;
import com.familyleague.league.service.LeagueService;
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

@Tag(name = "League", description = "League management — Admin only for mutations")
@RestController
@RequestMapping("/api/v1/leagues")
@RequiredArgsConstructor
public class LeagueController {

    private final LeagueService leagueService;

    @Operation(summary = "Create a new league")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<LeagueDto>> createLeague(
            @Valid @RequestBody CreateLeagueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(leagueService.createLeague(request),
                        "League created"));
    }

    @Operation(summary = "List all leagues")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<LeagueDto>>> getAllLeagues(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                leagueService.getAllLeagues(pageable, search), "Leagues fetched"));
    }

    @Operation(summary = "Get league by ID")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LeagueDto>> getLeagueById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(leagueService.getLeagueById(id),
                "League fetched"));
    }

    @Operation(summary = "Update a league")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LeagueDto>> updateLeague(
            @PathVariable Long id, @Valid @RequestBody CreateLeagueRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                leagueService.updateLeague(id, request), "League updated"));
    }

    @Operation(summary = "Soft-delete a league")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLeague(@PathVariable Long id) {
        leagueService.deleteLeague(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "League deleted"));
    }
}
