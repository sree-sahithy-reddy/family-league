package com.familyleague.league.mapper;

import com.familyleague.league.dto.SeasonDto;
import com.familyleague.league.entity.Season;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SeasonMapper {

    @Mapping(source = "league.id", target = "leagueId")
    @Mapping(source = "league.name", target = "leagueName")
    SeasonDto toDto(Season season);
}
