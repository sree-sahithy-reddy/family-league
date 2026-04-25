# TASK 09 — User Profile Module
> Complete TASK 03 before starting this.
> Task 03 created the User entity, repository, and auth endpoints. This task adds the
> user-facing profile read/update endpoints and the admin user management endpoints.

---

## What this task builds

```
com.familyleague.user/
├── entity/
│   └── User.java                  ← already exists from TASK 03 — do not recreate
├── repository/
│   └── UserRepository.java        ← already exists from TASK 03 — extend with new queries
├── dto/
│   ├── UpdateProfileRequest.java
│   └── UserProfileDto.java
├── mapper/
│   └── UserMapper.java
├── service/
│   ├── UserService.java
│   └── UserServiceImpl.java
└── controller/
    └── UserController.java
```

---

## Step 1 — Extend UserRepository

Add the following queries to `com/familyleague/user/repository/UserRepository.java`.
Do NOT recreate the file — only add the missing methods:

```java
// Used by admin to list all users paginated with optional search
@Query("SELECT u FROM User u WHERE u.isDeleted = false " +
       "AND (:search IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
       "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
Page<User> findAllActiveWithSearch(@Param("search") String search, Pageable pageable);

// Used by notification service — already referenced in TASK 08
List<User> findByRoleAndIsDeletedFalse(Role role);

Optional<User> findByIdAndIsDeletedFalse(Long id);
```

---

## Step 2 — DTOs

**UpdateProfileRequest.java** — only the fields a user is allowed to change.
Points, role, email, and password are NOT here.

```java
package com.familyleague.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

    @NotBlank(message = "Full name must not be blank")
    @Size(max = 255)
    String fullName,

    @Size(max = 100)
    String avatarName,

    @Size(max = 500)
    String profilePicUrl
) {}
```

**UserProfileDto.java** — the response shape exposed to clients. Never expose
`passwordHash`, `isDeleted`, or raw audit fields.

```java
package com.familyleague.user.dto;

import com.familyleague.auth.entity.Role;
import java.time.LocalDateTime;

public record UserProfileDto(
    Long id,
    String email,
    String fullName,
    Role role,
    String avatarName,
    String profilePicUrl,
    LocalDateTime createdAt
) {}
```

---

## Step 3 — UserMapper

Create `com/familyleague/user/mapper/UserMapper.java`:

```java
package com.familyleague.user.mapper;

import com.familyleague.user.dto.UserProfileDto;
import com.familyleague.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserProfileDto toDto(User user);
}
```

---

## Step 4 — UserService interface

Create `com/familyleague/user/service/UserService.java`:

```java
package com.familyleague.user.service;

import com.familyleague.user.dto.UpdateProfileRequest;
import com.familyleague.user.dto.UserProfileDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    /** Returns the profile of the currently authenticated user. */
    UserProfileDto getMyProfile(String email);

    /** Updates avatar name, profile pic, and full name for the currently authenticated user. */
    UserProfileDto updateMyProfile(String email, UpdateProfileRequest request);

    /** Admin: retrieve any user by ID. */
    UserProfileDto getUserById(Long id);

    /** Admin: list all active users with optional search. */
    Page<UserProfileDto> getAllUsers(String search, Pageable pageable);

    /** Admin: soft-delete a user account. */
    void deleteUser(Long id);
}
```

---

## Step 5 — UserServiceImpl

Create `com/familyleague/user/service/UserServiceImpl.java`:

```java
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
        User user = findActiveUserByEmail(email);
        log.debug("Profile fetched for email={}", email);
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserProfileDto updateMyProfile(String email, UpdateProfileRequest request) {
        User user = findActiveUserByEmail(email);

        user.setFullName(request.fullName());
        user.setAvatarName(request.avatarName());
        user.setProfilePicUrl(request.profilePicUrl());

        user = userRepository.save(user);
        log.info("Profile updated for userId={}", user.getId());
        return userMapper.toDto(user);
    }

    @Override
    public UserProfileDto getUserById(Long id) {
        User user = userRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return userMapper.toDto(user);
    }

    @Override
    public Page<UserProfileDto> getAllUsers(String search, Pageable pageable) {
        return userRepository.findAllActiveWithSearch(search, pageable)
                .map(userMapper::toDto);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        // Soft delete — never hard delete (copilot-instructions rule 3)
        user.setDeleted(true);
        userRepository.save(user);
        log.info("User soft-deleted: userId={}", id);
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private User findActiveUserByEmail(String email) {
        return userRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + email));
    }
}
```

---

## Step 6 — UserController

Create `com/familyleague/user/controller/UserController.java`:

```java
package com.familyleague.user.controller;

import com.familyleague.common.response.ApiResponse;
import com.familyleague.user.dto.UpdateProfileRequest;
import com.familyleague.user.dto.UserProfileDto;
import com.familyleague.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User", description = "User profile management")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ── Authenticated user's own profile ────────────────────────────────────

    @Operation(summary = "Get my profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileDto>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserProfileDto dto = userService.getMyProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(dto, "Profile fetched"));
    }

    @Operation(summary = "Update my profile (full name, avatar, profile pic)")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {
        UserProfileDto dto = userService.updateMyProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.ok(dto, "Profile updated"));
    }

    // ── Admin-only endpoints ─────────────────────────────────────────────────

    @Operation(summary = "Admin: list all users with optional search")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserProfileDto>>> getAllUsers(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10, sort = "fullName") Pageable pageable) {
        Page<UserProfileDto> page = userService.getAllUsers(search, pageable);
        return ResponseEntity.ok(ApiResponse.ok(page, "Users fetched"));
    }

    @Operation(summary = "Admin: get any user by ID")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserProfileDto>> getUserById(@PathVariable Long id) {
        UserProfileDto dto = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.ok(dto, "User fetched"));
    }

    @Operation(summary = "Admin: soft-delete a user")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "User deleted"));
    }
}
```

> **Important:** The `@AuthenticationPrincipal UserDetails` parameter binds the currently
> authenticated user from the JWT `SecurityContext`. Never accept `userId` from the request
> body for operations that mutate the caller's own data — always resolve identity from the token.

---

## Step 7 — Wire SecurityConfig permit list

In `SecurityConfig.java` (created in TASK 03), ensure the user endpoints are NOT on the
permit-all list. They must require authentication:

```java
.requestMatchers("/api/v1/users/**").authenticated()
```

The `@PreAuthorize` annotations on the controller handle the role distinction beyond that.

---

## Verification Checklist

- [ ] `GET /api/v1/users/me` (any authenticated user) returns own profile
- [ ] `PUT /api/v1/users/me` updates `fullName`, `avatarName`, `profilePicUrl` only — no role or points change
- [ ] `PUT /api/v1/users/me` with blank `fullName` returns 400 with field error
- [ ] `GET /api/v1/users` (admin token) returns paginated user list
- [ ] `GET /api/v1/users` with `?search=john` filters by name or email
- [ ] `DELETE /api/v1/users/{id}` (admin) soft-deletes — `isDeleted = true` in DB, user cannot log in
- [ ] `DELETE /api/v1/users/{id}` (user token) returns 403
- [ ] `mvn clean compile` passes
