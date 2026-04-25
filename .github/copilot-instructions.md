# Family League — GitHub Copilot Instructions

This is a **Spring Boot (Java) backend** for a multi-user sports prediction league platform.
Stack: Java 17+, Spring Boot 3.x, Maven, PostgreSQL, JWT (io.jsonwebtoken), Spring Data JPA,
Flyway, JavaMail, SpringDoc OpenAPI.

Read every rule below before generating any code. Each rule includes the reason it exists.

---

## 1. Project Structure

Organise code **by feature module**, not by layer. Each feature is a self-contained package.

```
com.familyleague
├── auth/           # JWT filter, login, register, token service
├── user/           # User entity, profile, role management
├── league/         # League (umbrella) + Season (instance) + Team
├── match/          # Match schedule, lock-time enforcement
├── prediction/     # Prediction submission, visibility rules
├── result/         # Admin result publishing, point calculation
├── leaderboard/    # Score aggregation and ranking
├── notification/   # Email service, scheduled jobs, email_log
├── admin/          # Admin-only bulk actions
├── audit/          # BaseEntity with audit fields
└── common/         # ApiResponse, exceptions, pagination utils
```

**Why:** A layer-based structure (controller/, service/, repository/ at root) causes unrelated
classes to be coupled. Feature modules make it easy to reason about, test, and extend one
domain without touching others.

---

## 2. Base Entity — Always Extend It

Every JPA entity **must** extend `BaseEntity`. Never add audit fields manually to individual entities.

```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(updatable = false)
    private String createdBy;

    @LastModifiedBy
    private String updatedBy;

    @Column(nullable = false)
    private boolean isDeleted = false;
}
```

Enable auditing at the application level:
```java
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
```

**Why:** The BRD requires all data changes to carry standard audit data. Centralising this
in `BaseEntity` ensures no entity ever ships without it. `@EntityListeners` makes it
automatic — no manual setting in service code.

---

## 3. Soft Delete — Never Hard Delete

**Never use `repository.delete()` or `repository.deleteById()`.** All deletes must set
`isDeleted = true`.

```java
// CORRECT
entity.setDeleted(true);
repository.save(entity);

// WRONG — never do this
repository.delete(entity);
```

Add a global filter or use `@Where(clause = "is_deleted = false")` on entities so deleted
records are excluded from all queries automatically.

If a hard delete is ever genuinely needed, it must be logged as a decision in `DECISION_LOG.md`
with justification before the code is written.

**Why:** The BRD explicitly states no records are permanently deleted unless the need is
documented. Soft delete preserves audit trails and allows data recovery.

---

## 4. Consistent API Response Envelope

Every controller method must return `ApiResponse<T>`. Never return raw objects, `ResponseEntity<Object>`,
or plain strings from controllers.

```java
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private String message;
    private LocalDateTime timestamp;
    private String path;          // request URI
    private int status;           // HTTP status code
}
```

**Why:** The BRD requires consistent API agreements across all endpoints. A uniform envelope
lets clients handle success and error cases with one parsing strategy instead of guessing
the shape per endpoint.

---

## 5. JWT Authentication — How It Works Here

Use `io.jsonwebtoken` (JJWT). Never use Spring Session or HTTP Basic in this project.

- On login: generate a signed JWT containing `userId`, `email`, and `role`.
- On every request: a `JwtAuthenticationFilter extends OncePerRequestFilter` extracts and
  validates the token, then sets the `SecurityContext`.
- Token secret and expiry must come from `application.yml` — never hardcoded.

```yaml
app:
  jwt:
    secret: ${JWT_SECRET}          # injected via environment variable
    expiration-ms: 86400000        # 24 hours
```

**Why:** The BRD mandates JWT-based session management with role-based protection on all
admin routes. Secrets in `application.yml` with environment variable interpolation prevents
credentials from appearing in source control.

---

## 6. Role-Based Access Control

Two roles exist: `ROLE_ADMIN` and `ROLE_USER`.

Use `@PreAuthorize` at the method level — not inline `if` checks in service code.

```java
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> publishResult(...) { ... }

@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
public ResponseEntity<?> getLeague(...) { ... }
```

Enable method security:
```java
@EnableMethodSecurity
```

**Why:** The BRD states APIs must be protected by persona-based access. Annotation-driven
security is declarative and auditable — the access rule lives at the method signature,
not buried in business logic.

---

## 7. Prediction Lock Enforcement

**The lock must be enforced in the service layer — not just in the UI or via a scheduled job.**

Before saving any match prediction, always check:

```java
if (LocalDateTime.now().isAfter(match.getLockTime())) {
    throw new PredictionLockedException("Prediction window is closed for match: " + match.getId());
}
```

For league-level predictions, check:
```java
if (LocalDateTime.now().isAfter(season.getLeaguePredictionLockTime())) {
    throw new PredictionLockedException("League prediction window is closed.");
}
```

Lock times are computed when the match/season is created:
- Match lock = `matchStartTime minus 1 hour`
- League lock = `firstMatchStartTime minus 4 hours`

Store the computed lock time as a column, not derived on the fly, so it can be indexed and
queried by the scheduler.

**Why:** The BRD states prediction lock must be enforced server-side. Relying only on
frontend disabling or scheduled cleanup is insufficient — any direct API call would bypass it.

---

## 8. Points Are Never Accepted via API

The `points` field on any entity must never be settable through a request body or path param.
Points are computed server-side only, triggered by admin publishing a result.

- Exclude `points` from all request DTOs.
- Point calculation logic lives in `ResultService` and is triggered by `publishResult()`.
- Even `ROLE_ADMIN` cannot set points directly via API.

```java
// In ResultService — only place points are ever written
private void calculateAndAssignPoints(Result result) {
    // fetch predictions, compare, assign — no external input
}
```

**Why:** The BRD explicitly states "Points must never be accepted via API, system calculates
(Not even by Admin)." This is a data integrity rule — externally accepted points would make
the leaderboard gameable.

---

## 9. Prediction Visibility Rule

A user must not see other users' predictions until the prediction window is closed
(i.e., after `match.lockTime` has passed).

Enforce in the service layer:

```java
if (LocalDateTime.now().isBefore(match.getLockTime())) {
    // return only the requesting user's own predictions
} else {
    // return all predictions — head-to-head view is now open
}
```

**Why:** The BRD states users may only see each other's predictions after the window closes.
This prevents copying predictions before the deadline.

---

## 10. List Endpoints — Always Pageable

Any endpoint returning a collection must support pagination, sorting, and search/filter.

```java
@GetMapping
public ResponseEntity<ApiResponse<Page<MatchDto>>> getMatches(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "startTime") String sortBy,
        @RequestParam(defaultValue = "asc") String direction,
        @RequestParam(required = false) String search) { ... }
```

**Why:** The BRD requires pagination, search, and sort on all applicable APIs. Unbounded
queries on large datasets are a performance and scalability risk.

---

## 11. DTOs and Entity Mapping

Never expose JPA entities directly from controllers. Always map to/from DTOs.

Use **MapStruct** for all entity-DTO conversions:

```java
@Mapper(componentModel = "spring")
public interface MatchMapper {
    MatchDto toDto(Match match);
    Match toEntity(CreateMatchRequest request);
}
```

**Why:** Exposing entities directly leaks internal structure, can trigger lazy-load exceptions,
and risks exposing fields like `isDeleted` or raw audit data that must not appear in responses.

---

## 12. Exception Handling — Centralised Only

All exceptions are caught and formatted in one place: `GlobalExceptionHandler`.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PredictionLockedException.class)
    public ResponseEntity<ApiResponse<Void>> handlePredictionLocked(PredictionLockedException ex) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        return buildError(HttpStatus.FORBIDDEN, "Access denied");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }
}
```

Custom exceptions to create and use:
- `PredictionLockedException` — prediction window has closed
- `LeagueClosedException` — league is closed, no amendments allowed
- `ResourceNotFoundException` — entity not found (triggers 404)
- `DuplicatePredictionException` — user already predicted for this match

**Why:** Scattered try-catch blocks across controllers produce inconsistent error shapes.
A single handler guarantees every error returns the same `ApiResponse` envelope.

---

## 13. Logging

Use **SLF4J with Logback**. Use `@Slf4j` (Lombok) on every class that logs.

Log levels:
- `DEBUG` — service layer internal steps
- `INFO` — controller request received, result published, email sent, job triggered
- `WARN` — retryable issues, deprecated usage
- `ERROR` — caught exceptions, failed email sends

Configure Logback for **both console and rolling file appender** in `logback-spring.xml`.
File log must roll daily and keep 30 days of history.

**Never log:** passwords, raw JWT strings, or personal data (email, phone) at INFO or above.

**Why:** The BRD mandates console and file logging. Rolling files prevent disk exhaustion.
Sensitive data in logs is a security compliance issue.

---

## 14. Scheduled Jobs

All scheduled tasks use `@Scheduled` with cron expressions **externalised to `application.yml`**.

```java
@Scheduled(cron = "${app.scheduler.pre-match-reminder-cron}")
public void sendPreMatchReminders() { ... }

@Scheduled(cron = "${app.scheduler.league-lock-check-cron}")
public void checkAndLockLeaguePredictions() { ... }
```

```yaml
app:
  scheduler:
    pre-match-reminder-cron: "0 0 * * * *"
    league-lock-check-cron:  "0 */15 * * * *"
```

**Why:** Hardcoded cron strings cannot be changed without recompiling. The BRD states
"configurability to the max" — scheduling intervals are operational decisions, not code.

---

## 15. Async Operations

Leaderboard recalculation must run asynchronously after result publication. Use `@Async`.

```java
@Async
public CompletableFuture<Void> recalculateLeaderboard(Long seasonId) { ... }
```

After completion, notify the admin via email. Define a dedicated `ThreadPoolTaskExecutor`
so async tasks do not share the pool with `@Scheduled` jobs.

**Why:** The BRD states leaderboard calculations must be async and admin must be informed
by email on completion. Blocking the result-publish API call on heavy computation degrades
response time.

---

## 16. Email Service and Email Log

Every email sent must be persisted in `email_log` regardless of success or failure.

`email_log` columns: `id`, `recipient_email`, `event_type`, `subject`, `body_summary`,
`status` (SENT / FAILED), `error_message`, `sent_at`, plus all `BaseEntity` audit fields.

```java
emailLogRepository.save(EmailLog.builder()
    .recipientEmail(to)
    .eventType(eventType)
    .subject(subject)
    .status(success ? EmailStatus.SENT : EmailStatus.FAILED)
    .errorMessage(errorMsg)
    .sentAt(LocalDateTime.now())
    .build());
```

**Why:** The BRD states "all emails must be available in data store: when, to whom, for
what, timestamp, status." Without logging failures there is no way to audit missed
notifications or retry them.

---

## 17. League vs Season — Critical Domain Distinction

`League` is the **umbrella** (e.g. "IPL"). `Season` is an **instance** of that league
(e.g. "IPL 2025"). `Team` is independent of seasons.

```
League  (1) ──< Season  (many)
Season  (1) ──< Match   (many)
Season  (1) ──< LeaguePrediction (many)
Match   (1) ──< MatchPrediction  (many)
Team    (*)     participates in seasons via join table: season_team
```

Foreign keys on `Match` point to `Season`, not `League`.
Foreign keys on `LeaguePrediction` point to `Season`, not `League`.

**Why:** The BRD explicitly models League as umbrella and Season as instance. Getting this
wrong cascades to broken prediction, leaderboard, and lock-time logic across the entire system.

---

## 18. Closed League Is Immutable

Once a season is closed by admin, no data within it can be modified — not by users,
not by admin.

```java
if (season.getStatus() == SeasonStatus.CLOSED) {
    throw new LeagueClosedException("Season is closed. No amendments are permitted.");
}
```

Check this at the start of every service method that mutates match, prediction, or result
data within a season.

**Why:** The BRD states "closed leagues are accessible but without amend capability (not
even for Admin)." This protects the integrity of final results.

---

## 19. Database Migrations with Flyway

All schema changes go through Flyway scripts in `src/main/resources/db/migration/`.

Naming: `V{version}__{description}.sql` — e.g. `V1__create_users.sql`

```yaml
spring:
  flyway:
    enabled: true
    locations: classpath:db/migration
  jpa:
    hibernate:
      ddl-auto: validate    # Flyway owns schema — Hibernate only validates
```

**Never** use `ddl-auto=update` or `ddl-auto=create` outside a local scratch environment.

**Why:** `ddl-auto=update` is unpredictable in production — it may add columns but never
removes or renames them. Flyway provides versioned, repeatable, auditable migrations.

---

## 20. OpenAPI Documentation

Annotate every controller and method with SpringDoc annotations.

```java
@Tag(name = "Match", description = "Match scheduling and prediction lock management")
@RestController
public class MatchController {

    @Operation(summary = "Create a new match")
    @ApiResponse(responseCode = "201", description = "Match created")
    @ApiResponse(responseCode = "403", description = "Access denied")
    @PostMapping
    public ResponseEntity<ApiResponse<MatchDto>> createMatch(...) { ... }
}
```

**Why:** The BRD requires API documentation sufficient for the Admin persona to operate the
system independently. OpenAPI + Swagger UI is auto-generated from annotations — no separate
document to keep in sync.

---

## 21. Externalise All Configuration

No business-logic constant may be hardcoded in Java. Bind config with `@ConfigurationProperties`.

Values that must be externalised:
- JWT secret and expiry
- Match prediction lock offset (default: 60 minutes)
- League prediction lock offset (default: 240 minutes)
- Email sender address and SMTP settings
- All cron expressions
- Default pagination page size

```java
@ConfigurationProperties(prefix = "app")
public record AppProperties(JwtProperties jwt, SchedulerProperties scheduler) {}
```

**Why:** The BRD states "configurability to the max." Hardcoded values require code changes
and redeployment for what should be operational tuning.

---

## 22. Interface-Driven Service Layer

Every service must be defined as an interface and implemented separately.

```java
public interface MatchService {
    MatchDto createMatch(CreateMatchRequest request);
    Page<MatchDto> getMatches(Pageable pageable, String search);
}

@Service
public class MatchServiceImpl implements MatchService { ... }
```

**Why:** The BRD mandates interface-driven development. Interfaces make services mockable
in tests, swappable without changing call sites, and clarify the contract of each module.

---

## 23. Validation

Use Bean Validation on all request DTOs. Trigger with `@Valid` in controller parameters.

```java
public record CreateMatchRequest(
    @NotNull Long seasonId,
    @NotNull @Future LocalDateTime startTime,
    @NotBlank String homeTeamName,
    @NotBlank String awayTeamName
) {}
```

Validation errors (`MethodArgumentNotValidException`) are handled in `GlobalExceptionHandler`
and returned as structured `ApiResponse` with field-level error details.

**Why:** Failing fast at the controller boundary prevents invalid data from reaching the
service or database layer.

---

## 24. No Credentials in Source Code

The following must **never** appear in any file committed to the repository:
JWT signing secret, database password, SMTP password, any API key.

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

Provide `.env.example` with placeholder values. Add `.env` to `.gitignore`.

**Why:** Credentials in source control are a critical security vulnerability. Environment
variable injection is the standard practice.

---

## 25. What Copilot Must Not Generate

| Forbidden pattern | Use instead |
|---|---|
| `repository.delete()` / `deleteById()` | Soft delete: set `isDeleted = true` (rule 3) |
| `points` in any request DTO | Server-side calculation only in `ResultService` (rule 8) |
| Raw JPA entity returned from controller | Map to DTO via MapStruct (rule 11) |
| `ddl-auto=create` or `update` in non-scratch config | Flyway migrations (rule 19) |
| Hardcoded JWT secret, DB password, or SMTP password | Environment variables (rule 24) |
| `System.out.println()` | `@Slf4j` logger (rule 13) |
| Synchronous leaderboard recalculation inside result-publish | `@Async` method (rule 15) |
| Prediction returned without lock-time visibility check | Enforce gate in service (rule 9) |
| FK on `Match` pointing to `League` | FK must point to `Season` (rule 17) |

---

*Last updated: v1.0 — aligns with Family League BRD v1.0*