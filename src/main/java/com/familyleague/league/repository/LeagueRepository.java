package com.familyleague.league.repository;

import com.familyleague.league.entity.League;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeagueRepository extends JpaRepository<League, Long> {
    Page<League> findByDeletedFalse(Pageable pageable);
    Page<League> findByNameContainingIgnoreCaseAndDeletedFalse(String name, Pageable pageable);
    Optional<League> findByIdAndDeletedFalse(Long id);
    boolean existsByNameAndDeletedFalse(String name);
}
