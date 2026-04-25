package com.familyleague.prediction.service;

import com.familyleague.common.exception.DuplicatePredictionException;
import com.familyleague.common.exception.LeagueClosedException;
import com.familyleague.common.exception.PredictionLockedException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.league.entity.Season;
import com.familyleague.league.repository.SeasonRepository;
import com.familyleague.prediction.dto.LeaguePredictionDto;
import com.familyleague.prediction.dto.LeaguePredictionRequest;
import com.familyleague.prediction.entity.LeaguePrediction;
import com.familyleague.prediction.mapper.LeaguePredictionMapper;
import com.familyleague.prediction.repository.LeaguePredictionRepository;
import com.familyleague.user.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaguePredictionServiceImpl implements LeaguePredictionService {

    private final LeaguePredictionRepository leaguePredictionRepository;
    private final SeasonRepository seasonRepository;
    private final UserRepository userRepository;
    private final LeaguePredictionMapper leaguePredictionMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public LeaguePredictionDto submitPrediction(LeaguePredictionRequest request, Long userId) {
        Season season = seasonRepository.findByIdAndDeletedFalse(request.seasonId())
                .orElseThrow(() -> new ResourceNotFoundException("Season", request.seasonId()));

        if (season.isClosed()) {
            throw new LeagueClosedException("Season is closed.");
        }

        if (season.getLeaguePredictionLockTime() != null
                && LocalDateTime.now().isAfter(season.getLeaguePredictionLockTime())) {
            throw new PredictionLockedException("League prediction window is closed.");
        }

        leaguePredictionRepository
                .findBySeasonIdAndUserIdAndDeletedFalse(request.seasonId(), userId)
                .ifPresent(p -> {
                    throw new DuplicatePredictionException(
                            "You have already submitted a league prediction for this season.");
                });

        String rankingsJson;
        try {
            rankingsJson = objectMapper.writeValueAsString(request.teamRankings());
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid team rankings format.");
        }

        LeaguePrediction prediction = LeaguePrediction.builder()
                .season(season)
                .user(userRepository.getReferenceById(userId))
                .teamRankings(rankingsJson)
                .build();

        prediction = leaguePredictionRepository.save(prediction);
        log.info("League prediction saved: userId={}, seasonId={}", userId,
                request.seasonId());
        return leaguePredictionMapper.toDto(prediction);
    }

    @Override
    public List<LeaguePredictionDto> getPredictionsForSeason(Long seasonId,
            Long requestingUserId) {
        Season season = seasonRepository.findByIdAndDeletedFalse(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("Season", seasonId));

        List<LeaguePrediction> predictions =
                leaguePredictionRepository.findBySeasonIdAndDeletedFalse(seasonId);

        // Visibility: only own prediction visible before lock, all after lock
        if (season.getLeaguePredictionLockTime() != null
                && LocalDateTime.now().isBefore(season.getLeaguePredictionLockTime())) {
            return predictions.stream()
                    .filter(p -> p.getUser().getId().equals(requestingUserId))
                    .map(leaguePredictionMapper::toDto)
                    .toList();
        }

        return predictions.stream().map(leaguePredictionMapper::toDto).toList();
    }

    @Override
    public List<LeaguePredictionDto> getMyLeaguePredictions(Long userId) {
        return leaguePredictionRepository.findByUserIdAndDeletedFalse(userId)
                .stream().map(leaguePredictionMapper::toDto).toList();
    }
}
