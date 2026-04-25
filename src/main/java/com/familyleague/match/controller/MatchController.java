package com.familyleague.match.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.match.dto.CreateMatchRequest;
import com.familyleague.match.dto.MatchDto;
import com.familyleague.match.service.MatchService;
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

@Tag(name = "Match", description = "Match scheduling within a season")
@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @Operation(summary = "Create a new match")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<MatchDto>> createMatch(
            @Valid @RequestBody CreateMatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(matchService.createMatch(request), "Match created"));
    }

    @Operation(summary = "List matches for a season")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/season/{seasonId}")
    public ResponseEntity<ApiResponse<Page<MatchDto>>> getMatchesBySeason(
            @PathVariable Long seasonId,
            @PageableDefault(size = 10, sort = "startTime") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                matchService.getMatchesBySeason(seasonId, pageable), "Matches fetched"));
    }

    @Operation(summary = "Get match by ID")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MatchDto>> getMatchById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(matchService.getMatchById(id),
                "Match fetched"));
    }

    @Operation(summary = "Soft-delete a match")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMatch(@PathVariable Long id) {
        matchService.deleteMatch(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Match deleted"));
    }
}
