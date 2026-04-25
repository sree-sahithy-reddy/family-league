package com.familyleague.prediction.service;

import com.familyleague.prediction.dto.MatchPredictionDto;
import com.familyleague.prediction.dto.MatchPredictionRequest;

import java.util.List;

public interface MatchPredictionService {
    MatchPredictionDto submitPrediction(MatchPredictionRequest request, Long userId);
    List<MatchPredictionDto> getPredictionsForMatch(Long matchId, Long requestingUserId);
    List<MatchPredictionDto> getMyPredictions(Long userId);
}
