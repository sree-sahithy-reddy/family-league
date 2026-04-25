package com.familyleague.league.service;

import com.familyleague.league.dto.CreateTeamRequest;
import com.familyleague.league.dto.TeamDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TeamService {
    TeamDto createTeam(CreateTeamRequest request);
    Page<TeamDto> getAllTeams(Pageable pageable);
    TeamDto getTeamById(Long id);
    TeamDto updateTeam(Long id, CreateTeamRequest request);
    void deleteTeam(Long id);
}
