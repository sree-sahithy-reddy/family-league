package com.familyleague.league.mapper;

import com.familyleague.league.dto.TeamDto;
import com.familyleague.league.entity.Team;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TeamMapper {
    TeamDto toDto(Team team);
}
