package com.familyleague.league.repository;

import com.familyleague.league.entity.Season;
import com.familyleague.league.entity.SeasonStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeasonRepository extends JpaRepository<Season, Long> {
    Page<Season> findByLeagueIdAndDeletedFalse(Long leagueId, Pageable pageable);
    Optional<Season> findByIdAndDeletedFalse(Long id);
    List<Season> findByStatusAndDeletedFalse(SeasonStatus status);
}
