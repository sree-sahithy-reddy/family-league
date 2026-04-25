package com.familyleague.prediction.repository;

import com.familyleague.prediction.entity.LeaguePrediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaguePredictionRepository extends JpaRepository<LeaguePrediction, Long> {

    Optional<LeaguePrediction> findBySeasonIdAndUserIdAndDeletedFalse(
            Long seasonId, Long userId);

    List<LeaguePrediction> findBySeasonIdAndDeletedFalse(Long seasonId);

    List<LeaguePrediction> findByUserIdAndDeletedFalse(Long userId);
}
