# TASK 02 — Common Layer (Shared Foundation)
> Complete TASK 01 before starting this.
> Every module in the project imports from this layer. Build it completely before any feature module.

---

## What this task builds

```
com.familyleague.common
├── response/
│   └── ApiResponse.java
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── PredictionLockedException.java
│   ├── LeagueClosedException.java
│   ├── DuplicatePredictionException.java
│   └── GlobalExceptionHandler.java
└── config/
    └── AppProperties.java

com.familyleague.audit
├── BaseEntity.java
└── AuditorConfig.java
```

---

## Step 1 — ApiResponse wrapper

Create `com/familyleague/common/response/ApiResponse.java`.

Every controller in the project returns `ApiResponse<T>`. Never return raw objects.

```java
package com.familyleague.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private int status;
    private String message;
    private T data;
    private String path;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    // Convenience factory methods
    public static <T> ApiResponse<T> ok(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(200)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> created(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(201)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(int status, String message, String path) {
        return ApiResponse.<T>builder()
                .success(false)
                .status(status)
                .message(message)
                .path(path)
                .build();
    }
}
```

---

## Step 2 — Custom exceptions

Create each exception in `com/familyleague/common/exception/`.

**ResourceNotFoundException** — used when any entity is not found by ID:
```java
package com.familyleague.common.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
    public ResourceNotFoundException(String entity, Long id) {
        super(entity + " not found with id: " + id);
    }
}
```

**PredictionLockedException** — used when the prediction window has closed:
```java
package com.familyleague.common.exception;

public class PredictionLockedException extends RuntimeException {
    public PredictionLockedException(String message) {
        super(message);
    }
}
```

**LeagueClosedException** — used when attempting to amend a closed season:
```java
package com.familyleague.common.exception;

public class LeagueClosedException extends RuntimeException {
    public LeagueClosedException(String message) {
        super(message);
    }
}
```

**DuplicatePredictionException** — used when a user submits a second prediction for the same match:
```java
package com.familyleague.common.exception;

public class DuplicatePredictionException extends RuntimeException {
    public DuplicatePredictionException(String message) {
        super(message);
    }
}
```

---

## Step 3 — GlobalExceptionHandler

Create `com/familyleague/common/exception/GlobalExceptionHandler.java`.

This is the **only** place exceptions are caught and formatted. Do not add try-catch blocks
in controllers or services for business exceptions — throw them and let this handle them.

```java
package com.familyleague.common.exception;

import com.familyleague.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(PredictionLockedException.class)
    public ResponseEntity<ApiResponse<Void>> handlePredictionLocked(
            PredictionLockedException ex, HttpServletRequest request) {
        log.warn("Prediction locked: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(LeagueClosedException.class)
    public ResponseEntity<ApiResponse<Void>> handleLeagueClosed(
            LeagueClosedException ex, HttpServletRequest request) {
        log.warn("League closed: {}", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(DuplicatePredictionException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicatePrediction(
            DuplicatePredictionException ex, HttpServletRequest request) {
        log.warn("Duplicate prediction: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("Validation failed: {}", errors);
        return build(HttpStatus.BAD_REQUEST, errors, request.getRequestURI());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Access denied at: {}", request.getRequestURI());
        return build(HttpStatus.FORBIDDEN, "Access denied", request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request.getRequestURI());
    }

    private ResponseEntity<ApiResponse<Void>> build(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status)
                .body(ApiResponse.error(status.value(), message, path));
    }
}
```

---

## Step 4 — AppProperties configuration binding

Create `com/familyleague/common/config/AppProperties.java`.

This binds all `app.*` values from `application.yml` into a typed, injectable config object.
Inject this class wherever a config value is needed — never use `@Value` for app-specific config.

```java
package com.familyleague.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Prediction prediction = new Prediction();
    private Scheduler scheduler = new Scheduler();
    private Pagination pagination = new Pagination();

    @Data
    public static class Jwt {
        private String secret;
        private long expirationMs;
    }

    @Data
    public static class Prediction {
        private int matchLockOffsetMinutes = 60;
        private int leagueLockOffsetMinutes = 240;
    }

    @Data
    public static class Scheduler {
        private String preMatchReminderCron;
        private String leagueLockCheckCron;
        private String resultReminderCron;
    }

    @Data
    public static class Pagination {
        private int defaultPageSize = 10;
        private int maxPageSize = 50;
    }
}
```

Add `@EnableConfigurationProperties(AppProperties.class)` to `FamilyLeagueApplication.java`.

---

## Step 5 — BaseEntity

Create `com/familyleague/audit/BaseEntity.java`.

Every JPA entity extends this. Do not add `createdAt`, `updatedAt`, `createdBy`, `updatedBy`,
or `isDeleted` to any entity manually — they come from here automatically.

```java
package com.familyleague.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;
}
```

---

## Step 6 — AuditorConfig

Create `com/familyleague/audit/AuditorConfig.java`.

This tells Spring JPA who the current user is when populating `createdBy` / `updatedBy`.

```java
package com.familyleague.audit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Configuration
public class AuditorConfig {

    @Bean(name = "auditorProvider")
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
                return Optional.of("system");
            }
            return Optional.of(auth.getName());
        };
    }
}
```

---

## Verification Checklist

Before marking TASK 02 complete, confirm:

- [ ] `ApiResponse.java` exists with `ok()`, `created()`, and `error()` factory methods
- [ ] All 4 custom exceptions exist in `common/exception/`
- [ ] `GlobalExceptionHandler` catches all listed exception types
- [ ] `AppProperties.java` binds all `app.*` config sections
- [ ] `BaseEntity.java` has all 5 audit fields with correct JPA annotations
- [ ] `AuditorConfig.java` is wired as `auditorProvider` bean
- [ ] `mvn clean compile` runs without errors