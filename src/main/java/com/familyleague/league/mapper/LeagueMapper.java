package com.familyleague.league.mapper;

import com.familyleague.league.dto.LeagueDto;
import com.familyleague.league.entity.League;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LeagueMapper {
    LeagueDto toDto(League league);
}
