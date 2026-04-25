package com.familyleague.match.service;

import com.familyleague.common.config.AppProperties;
import com.familyleague.common.exception.LeagueClosedException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.league.entity.Season;
import com.familyleague.league.entity.Team;
import com.familyleague.league.repository.SeasonRepository;
import com.familyleague.league.repository.TeamRepository;
import com.familyleague.match.dto.CreateMatchRequest;
import com.familyleague.match.dto.MatchDto;
import com.familyleague.match.entity.Match;
import com.familyleague.match.mapper.MatchMapper;
import com.familyleague.match.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final SeasonRepository seasonRepository;
    private final TeamRepository teamRepository;
    private final MatchMapper matchMapper;
    private final AppProperties appProperties;

    @Override
    @Transactional
    public MatchDto createMatch(CreateMatchRequest request) {
        Season season = seasonRepository.findByIdAndDeletedFalse(request.seasonId())
                .orElseThrow(() -> new ResourceNotFoundException("Season", request.seasonId()));

        if (season.isClosed()) {
            throw new LeagueClosedException("Cannot add matches to a closed season.");
        }

        Team homeTeam = teamRepository.findByIdAndDeletedFalse(request.homeTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team", request.homeTeamId()));
        Team awayTeam = teamRepository.findByIdAndDeletedFalse(request.awayTeamId())
                .orElseThrow(() -> new ResourceNotFoundException("Team", request.awayTeamId()));

        LocalDateTime lockTime = request.startTime()
                .minusMinutes(appProperties.getPrediction().getMatchLockOffsetMinutes());

        Match match = Match.builder()
                .season(season)
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .startTime(request.startTime())
                .lockTime(lockTime)
                .venue(request.venue())
                .matchNumber(request.matchNumber())
                .build();

        match = matchRepository.save(match);
        updateSeasonFirstMatchAndLockTime(season, request.startTime());

        log.info("Match created: id={}, season={}, lockTime={}",
                match.getId(), season.getId(), lockTime);
        return matchMapper.toDto(match);
    }

    @Override
    public Page<MatchDto> getMatchesBySeason(Long seasonId, Pageable pageable) {
        return matchRepository.findBySeasonIdAndDeletedFalse(seasonId, pageable)
                .map(matchMapper::toDto);
    }

    @Override
    public MatchDto getMatchById(Long id) {
        return matchMapper.toDto(findMatch(id));
    }

    @Override
    @Transactional
    public void deleteMatch(Long id) {
        Match match = findMatch(id);
        if (match.getSeason().isClosed()) {
            throw new LeagueClosedException("Season is closed. No amendments are permitted.");
        }
        match.setDeleted(true);
        matchRepository.save(match);
        log.info("Match soft-deleted: id={}", id);
    }

    private void updateSeasonFirstMatchAndLockTime(Season season,
            LocalDateTime candidateStartTime) {
        if (season.getFirstMatchStartTime() == null
                || candidateStartTime.isBefore(season.getFirstMatchStartTime())) {
            season.setFirstMatchStartTime(candidateStartTime);
            season.setLeaguePredictionLockTime(candidateStartTime.minusMinutes(
                    appProperties.getPrediction().getLeagueLockOffsetMinutes()));
            seasonRepository.save(season);
            log.info("Season {} league prediction lock time updated to: {}",
                    season.getId(), season.getLeaguePredictionLockTime());
        }
    }

    private Match findMatch(Long id) {
        return matchRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match", id));
    }
}
