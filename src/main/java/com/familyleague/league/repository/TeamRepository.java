package com.familyleague.league.repository;

import com.familyleague.league.entity.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    Page<Team> findByDeletedFalse(Pageable pageable);
    Optional<Team> findByIdAndDeletedFalse(Long id);
    boolean existsByNameAndDeletedFalse(String name);
}
