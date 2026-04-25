package com.familyleague.prediction.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.prediction.dto.LeaguePredictionDto;
import com.familyleague.prediction.dto.LeaguePredictionRequest;
import com.familyleague.prediction.service.LeaguePredictionService;
import com.familyleague.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "League Predictions", description = "League-level (tournament winner) predictions")
@RestController
@RequestMapping("/api/v1/predictions/leagues")
@RequiredArgsConstructor
public class LeaguePredictionController {

    private final LeaguePredictionService leaguePredictionService;

    @Operation(summary = "Submit a league prediction")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping
    public ResponseEntity<ApiResponse<LeaguePredictionDto>> submitPrediction(
            @Valid @RequestBody LeaguePredictionRequest request,
            @AuthenticationPrincipal User currentUser) {
        LeaguePredictionDto dto = leaguePredictionService.submitPrediction(
                request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(dto, "League prediction submitted"));
    }

    @Operation(summary = "Get predictions for a season (visibility enforced)")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/season/{seasonId}")
    public ResponseEntity<ApiResponse<List<LeaguePredictionDto>>> getPredictionsForSeason(
            @PathVariable Long seasonId,
            @AuthenticationPrincipal User currentUser) {
        List<LeaguePredictionDto> dtos = leaguePredictionService.getPredictionsForSeason(
                seasonId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(dtos, "League predictions fetched"));
    }

    @Operation(summary = "Get my league predictions")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<LeaguePredictionDto>>> getMyLeaguePredictions(
            @AuthenticationPrincipal User currentUser) {
        List<LeaguePredictionDto> dtos = leaguePredictionService.getMyLeaguePredictions(
                currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(dtos, "My league predictions fetched"));
    }
}
