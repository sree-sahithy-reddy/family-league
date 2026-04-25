package com.familyleague.match.repository;

import com.familyleague.match.entity.Match;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

    Page<Match> findBySeasonIdAndDeletedFalse(Long seasonId, Pageable pageable);

    Optional<Match> findByIdAndDeletedFalse(Long id);

    @Query("SELECT m FROM Match m WHERE m.lockTime BETWEEN :from AND :to " +
           "AND m.deleted = false")
    List<Match> findMatchesWithLockTimeBetween(
            @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
