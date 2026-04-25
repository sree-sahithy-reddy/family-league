package com.familyleague.result.service;

import com.familyleague.common.exception.LeagueClosedException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.leaderboard.service.LeaderboardService;
import com.familyleague.league.repository.TeamRepository;
import com.familyleague.match.entity.Match;
import com.familyleague.match.repository.MatchRepository;
import com.familyleague.prediction.entity.MatchPrediction;
import com.familyleague.prediction.repository.MatchPredictionRepository;
import com.familyleague.result.dto.MatchResultDto;
import com.familyleague.result.dto.PublishResultRequest;
import com.familyleague.result.entity.MatchResult;
import com.familyleague.result.mapper.MatchResultMapper;
import com.familyleague.result.repository.MatchResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResultServiceImpl implements ResultService {

    private final MatchResultRepository matchResultRepository;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final MatchPredictionRepository matchPredictionRepository;
    private final LeaderboardService leaderboardService;
    private final MatchResultMapper matchResultMapper;

    @Override
    @Transactional
    public MatchResultDto publishResult(PublishResultRequest request) {
        Match match = matchRepository.findByIdAndDeletedFalse(request.matchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match", request.matchId()));

        if (match.getSeason().isClosed()) {
            throw new LeagueClosedException(
                    "Cannot publish result for a closed season.");
        }

        if (matchResultRepository.existsByMatchIdAndDeletedFalse(request.matchId())) {
            throw new IllegalArgumentException(
                    "Result already published for match: " + request.matchId());
        }

        MatchResult result = MatchResult.builder()
                .match(match)
                .winnerTeam(request.winnerTeamId() != null
                        ? teamRepository.getReferenceById(request.winnerTeamId()) : null)
                .tossWinnerTeam(request.tossWinnerTeamId() != null
                        ? teamRepository.getReferenceById(request.tossWinnerTeamId()) : null)
                .playerOfMatch(request.playerOfMatch())
                .isTie(request.isTie())
                .publishedAt(LocalDateTime.now())
                .build();

        result = matchResultRepository.save(result);
        log.info("Result published for matchId={}", request.matchId());

        calculateAndSavePoints(result);

        // Async leaderboard recalculation — non-blocking
        leaderboardService.recalculateLeaderboard(match.getSeason().getId());

        return matchResultMapper.toDto(result);
    }

    @Override
    public MatchResultDto getResultByMatch(Long matchId) {
        return matchResultMapper.toDto(
                matchResultRepository.findByMatchIdAndDeletedFalse(matchId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Result not found for match: " + matchId)));
    }

    private void calculateAndSavePoints(MatchResult result) {
        List<MatchPrediction> predictions = matchPredictionRepository
                .findByMatchIdAndDeletedFalse(result.getMatch().getId());

        for (MatchPrediction prediction : predictions) {
            int points = calculateMatchPoints(prediction, result);
            prediction.setPointsAwarded(points);
            matchPredictionRepository.save(prediction);
        }

        log.info("Points calculated for {} predictions on matchId={}",
                predictions.size(), result.getMatch().getId());
    }

    private int calculateMatchPoints(MatchPrediction prediction, MatchResult result) {
        int points = 0;

        // Winner point (tie: all predictions get the point)
        if (result.isTie()) {
            points++;
        } else if (result.getWinnerTeam() != null && prediction.getPredictedWinner() != null
                && result.getWinnerTeam().getId()
                        .equals(prediction.getPredictedWinner().getId())) {
            points++;
        }

        // Toss winner point
        if (result.getTossWinnerTeam() != null
                && prediction.getPredictedTossWinner() != null
                && result.getTossWinnerTeam().getId()
                        .equals(prediction.getPredictedTossWinner().getId())) {
            points++;
        }

        // Player of the match point (case-insensitive)
        if (result.getPlayerOfMatch() != null
                && prediction.getPredictedPlayerOfMatch() != null
                && result.getPlayerOfMatch().trim().equalsIgnoreCase(
                        prediction.getPredictedPlayerOfMatch().trim())) {
            points++;
        }

        return points;
    }
}
