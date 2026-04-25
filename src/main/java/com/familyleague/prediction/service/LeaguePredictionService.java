package com.familyleague.prediction.service;

import com.familyleague.prediction.dto.LeaguePredictionDto;
import com.familyleague.prediction.dto.LeaguePredictionRequest;

import java.util.List;

public interface LeaguePredictionService {
    LeaguePredictionDto submitPrediction(LeaguePredictionRequest request, Long userId);
    List<LeaguePredictionDto> getPredictionsForSeason(Long seasonId, Long requestingUserId);
    List<LeaguePredictionDto> getMyLeaguePredictions(Long userId);
}
