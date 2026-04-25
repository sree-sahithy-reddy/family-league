package com.familyleague.leaderboard.mapper;

import com.familyleague.leaderboard.dto.LeaderboardDto;
import com.familyleague.leaderboard.entity.LeaderboardEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LeaderboardMapper {

    @Mapping(source = "season.id", target = "seasonId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.fullName", target = "userFullName")
    LeaderboardDto toDto(LeaderboardEntry entry);
}
