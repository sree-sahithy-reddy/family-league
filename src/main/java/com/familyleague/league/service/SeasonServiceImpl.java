package com.familyleague.league.service;

import com.familyleague.common.exception.LeagueClosedException;
import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.league.dto.CreateSeasonRequest;
import com.familyleague.league.dto.SeasonDto;
import com.familyleague.league.entity.League;
import com.familyleague.league.entity.Season;
import com.familyleague.league.entity.SeasonStatus;
import com.familyleague.league.entity.Team;
import com.familyleague.league.mapper.SeasonMapper;
import com.familyleague.league.repository.LeagueRepository;
import com.familyleague.league.repository.SeasonRepository;
import com.familyleague.league.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeasonServiceImpl implements SeasonService {

    private final SeasonRepository seasonRepository;
    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final SeasonMapper seasonMapper;

    @Override
    @Transactional
    public SeasonDto createSeason(CreateSeasonRequest request) {
        League league = leagueRepository.findByIdAndDeletedFalse(request.leagueId())
                .orElseThrow(() -> new ResourceNotFoundException("League", request.leagueId()));

        Season season = Season.builder()
                .league(league)
                .name(request.name())
                .build();
        season = seasonRepository.save(season);
        log.info("Season created: id={}, league={}", season.getId(), league.getName());
        return seasonMapper.toDto(season);
    }

    @Override
    public Page<SeasonDto> getSeasonsByLeague(Long leagueId, Pageable pageable) {
        return seasonRepository.findByLeagueIdAndDeletedFalse(leagueId, pageable)
                .map(seasonMapper::toDto);
    }

    @Override
    public SeasonDto getSeasonById(Long id) {
        return seasonMapper.toDto(findSeason(id));
    }

    @Override
    @Transactional
    public SeasonDto addTeamToSeason(Long seasonId, Long teamId) {
        Season season = findSeason(seasonId);
        if (season.isClosed()) {
            throw new LeagueClosedException("Season is closed. No amendments are permitted.");
        }
        Team team = teamRepository.findByIdAndDeletedFalse(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));
        season.getTeams().add(team);
        season = seasonRepository.save(season);
        log.info("Team {} added to season {}", teamId, seasonId);
        return seasonMapper.toDto(season);
    }

    @Override
    @Transactional
    public SeasonDto removeTeamFromSeason(Long seasonId, Long teamId) {
        Season season = findSeason(seasonId);
        if (season.isClosed()) {
            throw new LeagueClosedException("Season is closed. No amendments are permitted.");
        }
        season.getTeams().removeIf(t -> t.getId().equals(teamId));
        season = seasonRepository.save(season);
        log.info("Team {} removed from season {}", teamId, seasonId);
        return seasonMapper.toDto(season);
    }

    @Override
    @Transactional
    public SeasonDto activateSeason(Long id) {
        Season season = findSeason(id);
        if (season.isClosed()) {
            throw new LeagueClosedException("Season is closed. No amendments are permitted.");
        }
        season.setStatus(SeasonStatus.ACTIVE);
        season = seasonRepository.save(season);
        log.info("Season activated: seasonId={}", id);
        return seasonMapper.toDto(season);
    }

    @Override
    @Transactional
    public SeasonDto closeSeason(Long id) {
        Season season = findSeason(id);
        season.setStatus(SeasonStatus.CLOSED);
        season = seasonRepository.save(season);
        log.info("Season closed by admin: seasonId={}", id);
        return seasonMapper.toDto(season);
    }

    @Override
    @Transactional
    public void deleteSeason(Long id) {
        Season season = findSeason(id);
        if (season.isClosed()) {
            throw new LeagueClosedException("Season is closed. No amendments are permitted.");
        }
        season.setDeleted(true);
        seasonRepository.save(season);
        log.info("Season soft-deleted: id={}", id);
    }

    private Season findSeason(Long id) {
        return seasonRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Season", id));
    }
}
