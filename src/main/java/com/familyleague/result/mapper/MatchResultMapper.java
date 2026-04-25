package com.familyleague.result.mapper;

import com.familyleague.result.dto.MatchResultDto;
import com.familyleague.result.entity.MatchResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MatchResultMapper {

    @Mapping(source = "match.id", target = "matchId")
    @Mapping(source = "winnerTeam.id", target = "winnerTeamId")
    @Mapping(source = "winnerTeam.name", target = "winnerTeamName")
    @Mapping(source = "tossWinnerTeam.id", target = "tossWinnerTeamId")
    @Mapping(source = "tossWinnerTeam.name", target = "tossWinnerTeamName")
    @Mapping(source = "tie", target = "isTie")
    MatchResultDto toDto(MatchResult result);
}
