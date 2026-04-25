package com.familyleague.prediction.repository;

import com.familyleague.prediction.entity.MatchPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MatchPredictionRepository extends JpaRepository<MatchPrediction, Long> {

    Optional<MatchPrediction> findByMatchIdAndUserIdAndDeletedFalse(
            Long matchId, Long userId);

    List<MatchPrediction> findByMatchIdAndDeletedFalse(Long matchId);

    List<MatchPrediction> findByUserIdAndDeletedFalse(Long userId);

    @Query("SELECT p.user.id, SUM(p.pointsAwarded) FROM MatchPrediction p " +
           "WHERE p.match.season.id = :seasonId AND p.deleted = false " +
           "GROUP BY p.user.id")
    List<Object[]> sumPointsBySeasonId(@Param("seasonId") Long seasonId);

    @Query("SELECT p.user.id FROM MatchPrediction p " +
           "WHERE p.match.id = :matchId AND p.deleted = false")
    List<Long> findUserIdsByMatchId(@Param("matchId") Long matchId);
}
