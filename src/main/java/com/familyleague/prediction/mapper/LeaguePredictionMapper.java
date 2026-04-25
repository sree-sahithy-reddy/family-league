package com.familyleague.prediction.mapper;

import com.familyleague.prediction.dto.LeaguePredictionDto;
import com.familyleague.prediction.entity.LeaguePrediction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LeaguePredictionMapper {

    @Mapping(source = "season.id", target = "seasonId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.fullName", target = "userFullName")
    LeaguePredictionDto toDto(LeaguePrediction prediction);
}
