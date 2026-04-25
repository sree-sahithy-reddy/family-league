# AI Prompts — Family League

This file documents the key prompts and instructions used to guide GitHub Copilot during
the development of the Family League backend.

---

## System-Level Copilot Instructions

The project uses `.github/copilot-instructions.md` to enforce 25 architectural and coding
rules. Copilot reads these on every interaction and must follow them before generating code.

Key rules Copilot was guided to enforce:
- Feature-module package structure (`com.familyleague.<feature>`)
- Every entity extends `BaseEntity` (audit fields + soft delete)
- Soft delete only — never `repository.delete()` or `deleteById()`
- `ApiResponse<T>` envelope on every controller endpoint
- JJWT-based stateless JWT authentication, secret from environment variable
- `@PreAuthorize` RBAC at method level
- Prediction lock enforced in service layer (server-side, not UI)
- Points never accepted via API — always calculated in `ResultService`
- All collections paginated, sorted, and searchable
- DTOs only from controllers — MapStruct mappers between entities and DTOs
- Single `GlobalExceptionHandler` for all error responses
- SLF4J logging — no `System.out.println()`
- Cron expressions externalised to `application.yml`
- `@Async` for leaderboard recalculation
- Email log persisted for every send attempt (success and failure)
- Flyway migrations only — `ddl-auto: validate`
- No credentials in source code — environment variables

---

## Example Prompts Used

### Foundation Setup
```
"Set up the Maven pom.xml for a Spring Boot 3 project with PostgreSQL, Flyway, Spring Security,
JJWT 0.12.5, MapStruct, Lombok, springdoc-openapi, and JavaMail. Use feature-module package
structure under com.familyleague. Follow all rules in copilot-instructions.md."
```

### Auth Module
```
"Implement JWT authentication: JwtService (generate + validate tokens), JwtAuthenticationFilter
(OncePerRequestFilter), SecurityConfig (stateless, JWT filter chain, permit /auth/** and swagger),
AuthService + AuthController. JWT secret from application.yml via environment variable. Follow all
rules in copilot-instructions.md."
```

### Prediction Lock
```
"Implement MatchPredictionService. Enforce the prediction lock in the service layer by checking
LocalDateTime.now().isAfter(match.getLockTime()) and throwing PredictionLockedException. Apply
the visibility rule: only return other users' predictions after the lock time has passed. Follow
all rules in copilot-instructions.md."
```

### Result & Points
```
"Implement ResultServiceImpl. publishResult() must save the MatchResult, then calculate and assign
points to all MatchPrediction records for that match, then call leaderboardService.recalculateLeaderboard()
asynchronously. Points are never accepted via API — always computed server-side only. Follow all rules
in copilot-instructions.md."
```

### Email + Scheduler
```
"Implement EmailServiceImpl. Every sendEmail() call must persist an EmailLog record regardless of
success or failure (catch MailException, log the error, persist with status=FAILED). Then implement
SchedulerServiceImpl with @Scheduled methods for pre-match reminders and league lock warnings.
Cron expressions must come from application.yml. Follow all rules in copilot-instructions.md."
```

---

*Generated during Family League implementation — v1.0*
