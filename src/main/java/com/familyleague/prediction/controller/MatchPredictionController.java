package com.familyleague.prediction.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.prediction.dto.MatchPredictionDto;
import com.familyleague.prediction.dto.MatchPredictionRequest;
import com.familyleague.prediction.service.MatchPredictionService;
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

@Tag(name = "Match Predictions", description = "Match-level prediction submission")
@RestController
@RequestMapping("/api/v1/predictions/matches")
@RequiredArgsConstructor
public class MatchPredictionController {

    private final MatchPredictionService matchPredictionService;

    @Operation(summary = "Submit a match prediction")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping
    public ResponseEntity<ApiResponse<MatchPredictionDto>> submitPrediction(
            @Valid @RequestBody MatchPredictionRequest request,
            @AuthenticationPrincipal User currentUser) {
        MatchPredictionDto dto = matchPredictionService.submitPrediction(
                request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(dto, "Prediction submitted"));
    }

    @Operation(summary = "Get predictions for a match (visibility enforced)")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/match/{matchId}")
    public ResponseEntity<ApiResponse<List<MatchPredictionDto>>> getPredictionsForMatch(
            @PathVariable Long matchId,
            @AuthenticationPrincipal User currentUser) {
        List<MatchPredictionDto> dtos = matchPredictionService.getPredictionsForMatch(
                matchId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(dtos, "Predictions fetched"));
    }

    @Operation(summary = "Get my predictions across all matches")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<MatchPredictionDto>>> getMyPredictions(
            @AuthenticationPrincipal User currentUser) {
        List<MatchPredictionDto> dtos = matchPredictionService.getMyPredictions(
                currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(dtos, "My predictions fetched"));
    }
}
