# Decision Log

All non-obvious technical decisions are recorded here with justification.
Any deviation from copilot-instructions.md must be logged before the code is written.

---

## DL-001 — PostgreSQL over MySQL
**Date:** 2026-04-25
**Decision:** Use PostgreSQL as the primary datastore.
**Reason:** PostgreSQL has superior support for JSONB (used for league prediction team rankings),
better standards compliance, and stronger support in the Spring/Hibernate ecosystem.

## DL-002 — Flyway for schema migrations
**Date:** 2026-04-25
**Decision:** Use Flyway with `ddl-auto: validate`.
**Reason:** `ddl-auto: update` is unpredictable in production environments — it adds columns
but never removes or renames them. Flyway gives versioned, repeatable, auditable control over
schema changes.

## DL-003 — Feature-based package structure
**Date:** 2026-04-25
**Decision:** Organise code by feature module (auth, league, match, etc.) not by layer.
**Reason:** Layer-based structure (controller, service, repository at root) couples unrelated
concerns. Feature modules are independently navigable and testable.

## DL-004 — MapStruct for entity-DTO mapping
**Date:** 2026-04-25
**Decision:** Use MapStruct over manual mapping or ModelMapper.
**Reason:** MapStruct generates type-safe mapping code at compile time with no runtime
reflection overhead. It produces readable, debuggable code and integrates cleanly with Lombok.

## DL-005 — JSONB for league prediction team rankings
**Date:** 2026-04-25
**Decision:** Store team rankings as a JSONB column in `league_predictions`.
**Reason:** The number of teams per season is variable. A JSONB map of
`{"1": teamId, "2": teamId, ...}` avoids an additional normalised table while remaining
queryable in PostgreSQL.

## DL-006 — Soft delete via isDeleted flag on BaseEntity
**Date:** 2026-04-25
**Decision:** All deletes set `isDeleted = true`. Hard deletes require a DECISION_LOG entry.
**Reason:** PRD explicitly states no records are permanently deleted unless the need is
documented. Soft delete preserves audit trail and allows data recovery.

## DL-007 — Lock time stored as column, not derived at query time
**Date:** 2026-04-25
**Decision:** `lock_time` is a persisted column on `matches` and `seasons`, computed once at
entity creation.
**Reason:** Derived values cannot be indexed, making scheduler queries expensive. Storing
lock time as a column allows indexed range queries in pre-match reminder jobs.

## DL-008 — Spring Boot 3.4.5 instead of 3.2.5
**Date:** 2026-04-25
**Decision:** Upgraded from specified 3.2.5 to 3.4.5 (latest stable Spring Boot 3.x).
**Reason:** Project was initially generated with Spring Boot 4.0.5. Downgraded to latest
stable Spring Boot 3.x for full compatibility with all specified dependencies (JJWT 0.12.5,
springdoc 2.5.0). All Jakarta EE APIs and code patterns remain identical.
