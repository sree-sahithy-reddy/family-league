package com.familyleague.user.mapper;

import com.familyleague.user.dto.UserProfileDto;
import com.familyleague.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserProfileDto toDto(User user);
}
