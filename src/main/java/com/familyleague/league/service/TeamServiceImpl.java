package com.familyleague.league.service;

import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.league.dto.CreateTeamRequest;
import com.familyleague.league.dto.TeamDto;
import com.familyleague.league.entity.Team;
import com.familyleague.league.mapper.TeamMapper;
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
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final TeamMapper teamMapper;

    @Override
    @Transactional
    public TeamDto createTeam(CreateTeamRequest request) {
        if (teamRepository.existsByNameAndDeletedFalse(request.name())) {
            throw new IllegalArgumentException(
                    "Team already exists with name: " + request.name());
        }
        Team team = Team.builder()
                .name(request.name())
                .shortName(request.shortName())
                .logoUrl(request.logoUrl())
                .build();
        team = teamRepository.save(team);
        log.info("Team created: id={}, name={}", team.getId(), team.getName());
        return teamMapper.toDto(team);
    }

    @Override
    public Page<TeamDto> getAllTeams(Pageable pageable) {
        return teamRepository.findByDeletedFalse(pageable).map(teamMapper::toDto);
    }

    @Override
    public TeamDto getTeamById(Long id) {
        return teamMapper.toDto(findTeam(id));
    }

    @Override
    @Transactional
    public TeamDto updateTeam(Long id, CreateTeamRequest request) {
        Team team = findTeam(id);
        team.setName(request.name());
        team.setShortName(request.shortName());
        team.setLogoUrl(request.logoUrl());
        team = teamRepository.save(team);
        log.info("Team updated: id={}", id);
        return teamMapper.toDto(team);
    }

    @Override
    @Transactional
    public void deleteTeam(Long id) {
        Team team = findTeam(id);
        team.setDeleted(true);
        teamRepository.save(team);
        log.info("Team soft-deleted: id={}", id);
    }

    private Team findTeam(Long id) {
        return teamRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team", id));
    }
}
