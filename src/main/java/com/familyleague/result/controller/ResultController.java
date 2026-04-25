package com.familyleague.result.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.result.dto.MatchResultDto;
import com.familyleague.result.dto.PublishResultRequest;
import com.familyleague.result.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Results", description = "Match result publishing and retrieval")
@RestController
@RequestMapping("/api/v1/results")
@RequiredArgsConstructor
public class ResultController {

    private final ResultService resultService;

    @Operation(summary = "Publish result for a match")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Result published"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Result already published"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MatchResultDto>> publishResult(
            @Valid @RequestBody PublishResultRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.publishResult(request), "Result published"));
    }

    @Operation(summary = "Get result for a match")
    @GetMapping("/match/{matchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<MatchResultDto>> getResultByMatch(
            @PathVariable Long matchId) {
        return ResponseEntity.ok(ApiResponse.ok(resultService.getResultByMatch(matchId)));
    }
}
