package com.familyleague.user.service;

import com.familyleague.user.dto.UpdateProfileRequest;
import com.familyleague.user.dto.UserProfileDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserProfileDto getMyProfile(String email);
    UserProfileDto updateMyProfile(String email, UpdateProfileRequest request);
    Page<UserProfileDto> getAllUsers(Pageable pageable, String search);
    UserProfileDto getUserById(Long id);
    void deleteUser(Long id);
}
