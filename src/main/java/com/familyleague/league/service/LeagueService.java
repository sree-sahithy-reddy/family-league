package com.familyleague.league.service;

import com.familyleague.league.dto.CreateLeagueRequest;
import com.familyleague.league.dto.LeagueDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LeagueService {
    LeagueDto createLeague(CreateLeagueRequest request);
    Page<LeagueDto> getAllLeagues(Pageable pageable, String search);
    LeagueDto getLeagueById(Long id);
    LeagueDto updateLeague(Long id, CreateLeagueRequest request);
    void deleteLeague(Long id);
}
