# TASK 10 — AI Prompts Log & Submission Readiness
> Complete all previous tasks (01–09) before starting this.
> This task has no new code to write. It ensures the repo meets the submission checklist
> from the PRD and all AI tool usage is documented as required.

---

## What this task produces

```
(project root)/
├── README.md                       ← setup guide, links to all docs
├── DECISION_LOG.md                 ← already created in TASK 01 — add any outstanding entries
├── AI_PROMPTS.md                   ← new — required by PRD submission checklist
└── .env.example                    ← new — placeholder credentials, safe to commit
```

---

## Step 1 — Create `.env.example`

Create `.env.example` at the project root. This file is safe to commit.
The actual `.env` file must be in `.gitignore` and must never be committed.

```dotenv
# Copy this file to .env and fill in real values.
# Never commit .env to source control.

# ── Database ─────────────────────────────────────────────────────────────────
DB_URL=jdbc:postgresql://localhost:5432/familyleague
DB_USERNAME=postgres
DB_PASSWORD=changeme

# ── JWT ──────────────────────────────────────────────────────────────────────
# Generate with: openssl rand -base64 64
JWT_SECRET=replace-with-a-long-random-base64-string

# ── Email (SMTP) ──────────────────────────────────────────────────────────────
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
MAIL_FROM=your-email@gmail.com
```

Verify `.gitignore` at the project root already contains:
```
.env
```

If not, add it.

---

## Step 2 — Create `AI_PROMPTS.md`

The PRD submission checklist requires: *"Composition of all the AI Prompts mentioning the
AI Tool very clearly."*

Create `AI_PROMPTS.md` at the project root and fill it in as you work. Template:

```markdown
# AI Prompts Log

This file records all AI tool interactions used during development of Family League.
Required by the project submission checklist.

---

## Tool: GitHub Copilot (Claude Sonnet)

### Session 1 — Foundation & Project Setup
**Prompt:**
> [paste the prompt you used]

**What was generated / used:**
> [brief description of what code/config was kept, modified, or discarded]

---

### Session 2 — Auth & Security Module
**Prompt:**
> [paste the prompt you used]

**What was generated / used:**
> [brief description]

---

### Session 3 — League, Season & Team Module
**Prompt:**
> [paste the prompt you used]

**What was generated / used:**
> [brief description]

---

<!-- Add one section per significant AI interaction. Be specific about the tool and model. -->
```

> Fill in each section as you complete tasks. The log should be honest — note what the AI
> got right, what needed manual correction, and any decisions you overrode.

---

## Step 3 — Create `README.md` at project root

Create `README.md` at the project root with the following content.
Adjust any version numbers, port numbers, or paths that differ in your setup.

```markdown
# Family League — Backend API

A Spring Boot backend for a multi-user sports prediction league platform.

---

## Documentation Index

| Document | Location |
|---|---|
| Product Requirements | [.github/family-league-prd.md](.github/family-league-prd.md) |
| Copilot Instructions | [.github/copilot-instructions.md](.github/copilot-instructions.md) |
| Task Breakdowns | [.github/tasks-breakdown/](.github/tasks-breakdown/) |
| Decision Log | [DECISION_LOG.md](DECISION_LOG.md) |
| AI Prompts Log | [AI_PROMPTS.md](AI_PROMPTS.md) |
| OpenAPI (live) | http://localhost:8080/swagger-ui.html (when running) |

---

## Prerequisites

| Tool | Version |
|---|---|
| Java | 17 or later |
| Maven | 3.9 or later |
| PostgreSQL | 14 or later |

---

## Local Setup

### 1. Clone the repository

```bash
git clone <repo-url>
cd family-league
```

### 2. Create the PostgreSQL database

```sql
CREATE DATABASE familyleague;
```

### 3. Configure environment variables

```bash
cp .env.example .env
# Edit .env and fill in DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET, and mail settings
```

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The app starts on **http://localhost:8080**.

Flyway runs automatically on startup and applies all migrations in
`src/main/resources/db/migration/`.

### 5. Verify it's running

```bash
curl http://localhost:8080/actuator/health
```

Expected: `{"status":"UP"}`

---

## API Documentation

Swagger UI is available at:
**http://localhost:8080/swagger-ui.html**

OpenAPI JSON spec:
**http://localhost:8080/v3/api-docs**

---

## Key Endpoints Summary

| Module | Base Path |
|---|---|
| Auth | `/api/v1/auth` |
| User Profile | `/api/v1/users` |
| League & Season | `/api/v1/leagues`, `/api/v1/seasons` |
| Teams | `/api/v1/teams` |
| Matches | `/api/v1/matches` |
| Match Predictions | `/api/v1/predictions/matches` |
| League Predictions | `/api/v1/predictions/leagues` |
| Results | `/api/v1/results` |
| Leaderboard | `/api/v1/leaderboard` |
| Notifications | `/api/v1/notifications` |

---

## Running Tests

```bash
./mvnw test
```

---

## Environment Variables Reference

| Variable | Description | Example |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/familyleague` |
| `DB_USERNAME` | DB username | `postgres` |
| `DB_PASSWORD` | DB password | *(set in .env)* |
| `JWT_SECRET` | Base64 JWT signing secret (min 64 chars) | *(generated)* |
| `MAIL_HOST` | SMTP host | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP port | `587` |
| `MAIL_USERNAME` | SMTP username | `you@gmail.com` |
| `MAIL_PASSWORD` | SMTP app password | *(set in .env)* |
| `MAIL_FROM` | From address in emails | `you@gmail.com` |

---

## Architecture Notes

- Feature-module package structure under `com.familyleague`
- All entities extend `BaseEntity` (audit fields + soft delete)
- JWT authentication — no sessions, no cookies
- Flyway manages all schema changes (`ddl-auto: validate`)
- Leaderboard recalculation is async (`@Async`) after each result publication
- All list endpoints are paginated, sortable, and searchable
- Points are never accepted via API — server-side calculation only

See [DECISION_LOG.md](DECISION_LOG.md) for all non-obvious technical decisions.
```

---

## Step 4 — Final DECISION_LOG.md entries

Open `DECISION_LOG.md` (created in TASK 01) and add any outstanding decisions made
during development. Common entries to complete if not already logged:

```markdown
## DL-004 — MapStruct for entity-DTO mapping
**Date:** (fill in)
**Decision:** Use MapStruct over manual mapping or ModelMapper.
**Reason:** MapStruct generates type-safe mapping code at compile time with no runtime
reflection overhead. It produces readable, debuggable code and integrates with Lombok.

## DL-005 — JSONB for league prediction team rankings
**Date:** (fill in)
**Decision:** Store team rankings as JSONB column in `league_predictions`.
**Reason:** The number of teams per season is variable. A JSONB map of
`{"1": teamId, "2": teamId, ...}` avoids an additional normalised table
while remaining queryable in PostgreSQL.

## DL-006 — Soft delete via isDeleted flag on BaseEntity
**Date:** (fill in)
**Decision:** All deletes set `isDeleted = true`. Hard deletes require a DECISION_LOG entry.
**Reason:** PRD explicitly states no records are permanently deleted unless the need is
documented. Soft delete preserves audit trail and allows data recovery.

## DL-007 — Lock time stored as column, not derived at query time
**Date:** (fill in)
**Decision:** `lock_time` is a persisted column on `matches` and `seasons`, computed once
at entity creation.
**Reason:** Derived values cannot be indexed, making scheduler queries expensive.
Storing lock time as a column allows indexed range queries in pre-match reminder jobs.
```

---

## Verification Checklist

- [ ] `README.md` exists at project root and all doc links resolve correctly
- [ ] `.env.example` exists at project root and contains all required variables
- [ ] `.env` is listed in `.gitignore` and does NOT exist in the repo
- [ ] `AI_PROMPTS.md` exists and has at least one entry per major AI-assisted task
- [ ] `DECISION_LOG.md` has entries DL-001 through DL-007 (minimum)
- [ ] `git status` shows no untracked sensitive files (no `.env`, no credentials)
- [ ] App starts cleanly from a fresh clone following README steps
- [ ] `curl http://localhost:8080/actuator/health` returns `{"status":"UP"}`
- [ ] Swagger UI loads at `http://localhost:8080/swagger-ui.html`
- [ ] All endpoints in README summary table are reachable (even if some return 401)
- [ ] `mvn clean test` passes
