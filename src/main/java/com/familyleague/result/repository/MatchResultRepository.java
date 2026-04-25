package com.familyleague.result.repository;

import com.familyleague.result.entity.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {
    Optional<MatchResult> findByMatchIdAndDeletedFalse(Long matchId);
    boolean existsByMatchIdAndDeletedFalse(Long matchId);
}
