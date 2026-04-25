package com.familyleague.user.service;

import com.familyleague.common.exception.ResourceNotFoundException;
import com.familyleague.user.dto.UpdateProfileRequest;
import com.familyleague.user.dto.UserProfileDto;
import com.familyleague.user.entity.User;
import com.familyleague.user.mapper.UserMapper;
import com.familyleague.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserProfileDto getMyProfile(String email) {
        return userMapper.toDto(loadByEmail(email));
    }

    @Override
    @Transactional
    public UserProfileDto updateMyProfile(String email, UpdateProfileRequest request) {
        User user = loadByEmail(email);
        user.setFullName(request.fullName());
        if (request.avatarName() != null) user.setAvatarName(request.avatarName());
        if (request.profilePicUrl() != null) user.setProfilePicUrl(request.profilePicUrl());
        userRepository.save(user);
        log.info("Profile updated for email={}", email);
        return userMapper.toDto(user);
    }

    @Override
    public Page<UserProfileDto> getAllUsers(Pageable pageable, String search) {
        if (search != null && !search.isBlank()) {
            return userRepository.findAllActiveWithSearch(search, pageable)
                    .map(userMapper::toDto);
        }
        return userRepository.findAllByDeletedFalse(pageable)
                .map(userMapper::toDto);
    }

    @Override
    public UserProfileDto getUserById(Long id) {
        return userMapper.toDto(loadById(id));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = loadById(id);
        user.setDeleted(true);
        userRepository.save(user);
        log.info("User soft-deleted id={}", id);
    }

    private User loadByEmail(String email) {
        return userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    private User loadById(Long id) {
        return userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
