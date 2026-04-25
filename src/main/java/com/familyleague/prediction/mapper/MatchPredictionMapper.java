package com.familyleague.prediction.mapper;

import com.familyleague.prediction.dto.MatchPredictionDto;
import com.familyleague.prediction.entity.MatchPrediction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MatchPredictionMapper {

    @Mapping(source = "match.id", target = "matchId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.fullName", target = "userFullName")
    @Mapping(source = "predictedWinner.id", target = "predictedWinnerId")
    @Mapping(source = "predictedWinner.name", target = "predictedWinnerName")
    @Mapping(source = "predictedTossWinner.id", target = "predictedTossWinnerId")
    @Mapping(source = "predictedTossWinner.name", target = "predictedTossWinnerName")
    MatchPredictionDto toDto(MatchPrediction prediction);
}
