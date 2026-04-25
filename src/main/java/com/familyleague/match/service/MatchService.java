package com.familyleague.match.service;

import com.familyleague.match.dto.CreateMatchRequest;
import com.familyleague.match.dto.MatchDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MatchService {
    MatchDto createMatch(CreateMatchRequest request);
    Page<MatchDto> getMatchesBySeason(Long seasonId, Pageable pageable);
    MatchDto getMatchById(Long id);
    void deleteMatch(Long id);
}
