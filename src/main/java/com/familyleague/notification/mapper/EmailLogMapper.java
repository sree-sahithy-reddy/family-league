package com.familyleague.notification.mapper;

import com.familyleague.notification.dto.EmailLogDto;
import com.familyleague.notification.entity.EmailLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmailLogMapper {
    EmailLogDto toDto(EmailLog emailLog);
}
