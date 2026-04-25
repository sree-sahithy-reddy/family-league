package com.familyleague.prediction.service;

import com.familyleague.common.exception.DuplicatePredictionException;
import com.familyleague.common.exception.LeagueClosedException;
import com.familyleague.common.exception.PredictionLockedException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.league.repository.TeamRepository;
import com.familyleague.match.entity.Match;
import com.familyleague.match.repository.MatchRepository;
import com.familyleague.prediction.dto.MatchPredictionDto;
import com.familyleague.prediction.dto.MatchPredictionRequest;
import com.familyleague.prediction.entity.MatchPrediction;
import com.familyleague.prediction.mapper.MatchPredictionMapper;
import com.familyleague.prediction.repository.MatchPredictionRepository;
import com.familyleague.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchPredictionServiceImpl implements MatchPredictionService {

    private final MatchPredictionRepository matchPredictionRepository;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final MatchPredictionMapper matchPredictionMapper;

    @Override
    @Transactional
    public MatchPredictionDto submitPrediction(MatchPredictionRequest request, Long userId) {
        Match match = matchRepository.findByIdAndDeletedFalse(request.matchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match", request.matchId()));

        if (!match.isPredictionOpen()) {
            throw new PredictionLockedException(
                    "Prediction window is closed for match: " + request.matchId());
        }

        if (match.getSeason().isClosed()) {
            throw new LeagueClosedException("Season is closed.");
        }

        matchPredictionRepository
                .findByMatchIdAndUserIdAndDeletedFalse(request.matchId(), userId)
                .ifPresent(p -> {
                    throw new DuplicatePredictionException(
                            "You have already submitted a prediction for this match.");
                });

        MatchPrediction prediction = MatchPrediction.builder()
                .match(match)
                .user(userRepository.getReferenceById(userId))
                .predictedWinner(request.predictedWinnerId() != null
                        ? teamRepository.getReferenceById(request.predictedWinnerId()) : null)
                .predictedTossWinner(request.predictedTossWinnerId() != null
                        ? teamRepository.getReferenceById(request.predictedTossWinnerId()) : null)
                .predictedPlayerOfMatch(request.predictedPlayerOfMatch())
                .build();

        prediction = matchPredictionRepository.save(prediction);
        log.info("Match prediction saved: userId={}, matchId={}", userId, request.matchId());
        return matchPredictionMapper.toDto(prediction);
    }

    @Override
    public List<MatchPredictionDto> getPredictionsForMatch(Long matchId,
            Long requestingUserId) {
        Match match = matchRepository.findByIdAndDeletedFalse(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));

        List<MatchPrediction> predictions =
                matchPredictionRepository.findByMatchIdAndDeletedFalse(matchId);

        // Enforce visibility rule — only own predictions visible before lock
        if (match.isPredictionOpen()) {
            return predictions.stream()
                    .filter(p -> p.getUser().getId().equals(requestingUserId))
                    .map(matchPredictionMapper::toDto)
                    .toList();
        }

        return predictions.stream().map(matchPredictionMapper::toDto).toList();
    }

    @Override
    public List<MatchPredictionDto> getMyPredictions(Long userId) {
        return matchPredictionRepository.findByUserIdAndDeletedFalse(userId)
                .stream().map(matchPredictionMapper::toDto).toList();
    }
}
