package com.familyleague.league.service;

import com.familyleague.league.dto.CreateSeasonRequest;
import com.familyleague.league.dto.SeasonDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SeasonService {
    SeasonDto createSeason(CreateSeasonRequest request);
    Page<SeasonDto> getSeasonsByLeague(Long leagueId, Pageable pageable);
    SeasonDto getSeasonById(Long id);
    SeasonDto addTeamToSeason(Long seasonId, Long teamId);
    SeasonDto removeTeamFromSeason(Long seasonId, Long teamId);
    SeasonDto activateSeason(Long id);
    SeasonDto closeSeason(Long id);
    void deleteSeason(Long id);
}
