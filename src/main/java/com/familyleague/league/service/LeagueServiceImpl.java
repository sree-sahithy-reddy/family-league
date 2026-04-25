package com.familyleague.league.service;

import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.league.dto.CreateLeagueRequest;
import com.familyleague.league.dto.LeagueDto;
import com.familyleague.league.entity.League;
import com.familyleague.league.mapper.LeagueMapper;
import com.familyleague.league.repository.LeagueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeagueServiceImpl implements LeagueService {

    private final LeagueRepository leagueRepository;
    private final LeagueMapper leagueMapper;

    @Override
    @Transactional
    public LeagueDto createLeague(CreateLeagueRequest request) {
        if (leagueRepository.existsByNameAndDeletedFalse(request.name())) {
            throw new IllegalArgumentException(
                    "League already exists with name: " + request.name());
        }
        League league = League.builder()
                .name(request.name())
                .description(request.description())
                .build();
        league = leagueRepository.save(league);
        log.info("League created: id={}, name={}", league.getId(), league.getName());
        return leagueMapper.toDto(league);
    }

    @Override
    public Page<LeagueDto> getAllLeagues(Pageable pageable, String search) {
        if (StringUtils.hasText(search)) {
            return leagueRepository
                    .findByNameContainingIgnoreCaseAndDeletedFalse(search, pageable)
                    .map(leagueMapper::toDto);
        }
        return leagueRepository.findByDeletedFalse(pageable).map(leagueMapper::toDto);
    }

    @Override
    public LeagueDto getLeagueById(Long id) {
        return leagueMapper.toDto(findLeague(id));
    }

    @Override
    @Transactional
    public LeagueDto updateLeague(Long id, CreateLeagueRequest request) {
        League league = findLeague(id);
        league.setName(request.name());
        league.setDescription(request.description());
        league = leagueRepository.save(league);
        log.info("League updated: id={}", id);
        return leagueMapper.toDto(league);
    }

    @Override
    @Transactional
    public void deleteLeague(Long id) {
        League league = findLeague(id);
        league.setDeleted(true);
        leagueRepository.save(league);
        log.info("League soft-deleted: id={}", id);
    }

    private League findLeague(Long id) {
        return leagueRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("League", id));
    }
}
