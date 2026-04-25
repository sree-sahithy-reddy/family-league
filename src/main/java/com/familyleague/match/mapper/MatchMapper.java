package com.familyleague.match.mapper;

import com.familyleague.match.dto.MatchDto;
import com.familyleague.match.entity.Match;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MatchMapper {

    @Mapping(source = "season.id", target = "seasonId")
    @Mapping(source = "season.name", target = "seasonName")
    @Mapping(expression = "java(match.isPredictionOpen())", target = "predictionOpen")
    MatchDto toDto(Match match);
}
