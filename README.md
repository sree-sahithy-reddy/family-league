# Family League — Backend API

A multi-user sports prediction league platform built with **Spring Boot 3**, **PostgreSQL**, and **JWT authentication**.

## Features

- **Multi-league support** — umbrella League → versioned Season → Match hierarchy
- **Prediction system** — match-level (winner / toss / player of match) and league-level (team rankings)
- **Server-enforced locks** — prediction windows close 1 hour before match start; league predictions lock 4 hours before the first match
- **Automatic point calculation** — triggered on result publish, never accepted via API
- **Async leaderboard recalculation** — non-blocking after result publication
- **Email notifications** — pre-match reminders, league lock warnings, leaderboard updates (all logged)
- **Role-based access control** — `ROLE_USER` and `ROLE_ADMIN`, enforced with `@PreAuthorize`
- **Soft delete** — no data is permanently removed
- **Full audit trail** — every entity carries `createdAt`, `updatedAt`, `createdBy`, `updatedBy`

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.4.5 |
| Database | PostgreSQL |
| Migrations | Flyway |
| ORM | Spring Data JPA / Hibernate |
| Security | Spring Security + JJWT 0.12.5 |
| Mapping | MapStruct 1.5.5 |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Mail | Spring Mail (JavaMail) |
| Build | Maven |

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 14+

### 1. Create the Database
```sql
CREATE DATABASE familyleague;
```

### 2. Configure Environment Variables

Copy `.env.example` to `.env` and fill in the real values:
```bash
cp .env.example .env
```

Required variables:
```
DB_URL=jdbc:postgresql://localhost:5432/familyleague
DB_USERNAME=postgres
DB_PASSWORD=your_db_password
JWT_SECRET=your_base64_encoded_jwt_secret
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password
```

> **`JWT_SECRET` must be provided — there is no default.** The app will fail to start without it.
> Generate your own with:
> ```bash
> openssl rand -base64 32
> ```
> Paste the output as the value of `JWT_SECRET`. Each developer/tester should generate their own — never share or reuse a secret across environments.

### 3. Export environment variables and run

Using a `.env` file with a tool like `dotenv`:
```bash
export $(cat .env | xargs) && ./mvnw spring-boot:run
```

Or export manually:
```bash
export JWT_SECRET="<your-generated-secret>"
export DB_URL="jdbc:postgresql://localhost:5432/familyleague"
export DB_USERNAME="postgres"
export DB_PASSWORD="your_db_password"
./mvnw spring-boot:run
```

Flyway will automatically create all 12 tables on first boot. No manual schema setup needed.

### 4. Build as JAR (optional)
```bash
./mvnw clean package -DskipTests
export JWT_SECRET="<your-generated-secret>" && java -jar target/family-league-0.0.1-SNAPSHOT.jar
```

### 5. API Documentation

Swagger UI is available at:
```
http://localhost:8080/swagger-ui.html
```

Use the **Authorize** button in Swagger UI and paste the token from login as: `Bearer <token>`

---

## Testing via Swagger UI

Open **http://localhost:8080/swagger-ui.html** after starting the app.

---

### Step 1 — Register an Admin

`POST /api/v1/auth/register`

```json
{
  "email": "admin@demo.com",
  "password": "Admin123!",
  "fullName": "Demo Admin",
  "role": "ROLE_ADMIN"
}
```

---

### Step 2 — Login and Authorise

`POST /api/v1/auth/login`

```json
{
  "email": "admin@demo.com",
  "password": "Admin123!"
}
```

Copy the `token` from the response. Click the **Authorize** button at the top of Swagger UI and paste it in as:
```
Bearer <token>
```

All subsequent requests will now be sent as this admin.

---

### Step 3 — Create a League

`POST /api/v1/leagues`

```json
{
  "name": "IPL",
  "description": "Indian Premier League"
}
```

Note the `id` from the response (e.g. `1`).

---

### Step 4 — Create two Teams

`POST /api/v1/teams` — run twice:

```json
{ "name": "Mumbai Indians", "shortCode": "MI" }
```
```json
{ "name": "Chennai Super Kings", "shortCode": "CSK" }
```

Note the `id` of each team from the responses (e.g. `1` and `2`).

---

### Step 5 — Create a Season

`POST /api/v1/seasons`

```json
{
  "leagueId": 1,
  "name": "IPL 2025",
  "startDate": "2025-03-20",
  "endDate": "2025-05-25"
}
```

Note the season `id` (e.g. `1`).

---

### Step 6 — Add Teams to the Season

`POST /api/v1/seasons/{seasonId}/teams/{teamId}` — run twice:
- `/api/v1/seasons/1/teams/1`
- `/api/v1/seasons/1/teams/2`

Then activate it:

`PATCH /api/v1/seasons/1/activate`

---

### Step 7 — Create a Match

`POST /api/v1/matches`

```json
{
  "seasonId": 1,
  "homeTeamId": 1,
  "awayTeamId": 2,
  "startTime": "2026-12-01T14:00:00",
  "venue": "Wankhede Stadium"
}
```

> The lock time is automatically set to 1 hour before start. Predictions are open until then.

Note the match `id` (e.g. `1`).

---

### Step 8 — Register a regular User and switch token

`POST /api/v1/auth/register`

```json
{
  "email": "user@demo.com",
  "password": "User123!",
  "fullName": "Demo User"
}
```

Login with this user (`POST /api/v1/auth/login`), copy the new token and click **Authorize** again to switch to the user context.

---

### Step 9 — Submit a Match Prediction

`POST /api/v1/predictions/matches`

```json
{
  "matchId": 1,
  "predictedWinnerId": 1,
  "predictedTossWinnerId": 2,
  "predictedPlayerOfMatch": "Rohit Sharma"
}
```

---

### Step 10 — Submit a League Prediction

`POST /api/v1/predictions/leagues`

```json
{
  "seasonId": 1,
  "teamRankings": { "1": 1, "2": 2 }
}
```

> Key = finishing position, Value = team id. `"1": 1` means team 1 finishes first.

---

### Step 11 — Publish the Result (switch back to Admin token)

`POST /api/v1/results`

```json
{
  "matchId": 1,
  "winnerTeamId": 1,
  "tossWinnerTeamId": 2,
  "playerOfMatch": "Rohit Sharma"
}
```

> Points are calculated automatically. The leaderboard updates in the background.

---

### Step 12 — Check the Leaderboard

`GET /api/v1/leaderboard/season/1`

The user who predicted MI to win should have points awarded.

---

### RBAC Check

While using the **User token**, try:
- `GET /api/v1/users` → expect `403 Access Denied`
- `POST /api/v1/leagues` → expect `403 Access Denied`

---

## API Overview

| Module | Base Path | Auth Required |
|---|---|---|
| Auth | `/api/v1/auth` | Public |
| Users | `/api/v1/users` | USER / ADMIN |
| Leagues | `/api/v1/leagues` | USER / ADMIN |
| Teams | `/api/v1/teams` | USER / ADMIN |
| Seasons | `/api/v1/seasons` | USER / ADMIN |
| Matches | `/api/v1/matches` | USER / ADMIN |
| Predictions (match) | `/api/v1/predictions/matches` | USER / ADMIN |
| Predictions (league) | `/api/v1/predictions/leagues` | USER / ADMIN |
| Results | `/api/v1/results` | USER / ADMIN |
| Leaderboard | `/api/v1/leaderboard` | USER / ADMIN |
| Notifications | `/api/v1/notifications` | ADMIN only |

## Architecture

Code is organised by **feature module**, not by layer:

```
com.familyleague
├── auth/           # JWT filter, login, register, token service
├── user/           # User entity, profile, role management
├── league/         # League + Season + Team
├── match/          # Match schedule, lock-time enforcement
├── prediction/     # Prediction submission, visibility rules
├── result/         # Admin result publishing, point calculation
├── leaderboard/    # Score aggregation and ranking
├── notification/   # Email service, scheduled jobs, email_log
├── audit/          # BaseEntity with audit fields
└── common/         # ApiResponse, exceptions, config
```

## Key Design Decisions

See [DECISION_LOG.md](DECISION_LOG.md) for full decision rationale. Highlights:

- **Spring Boot 3.4.5** — JJWT 0.12.5 compatibility (DL-008)
- **Flyway** over `ddl-auto=update` for repeatable, auditable migrations (DL-002)
- **Stored lock time** — computed at match creation, indexed for scheduler queries (DL-007)
- **Soft delete only** — isDeleted flag on BaseEntity (DL-006)

## Running Tests
```bash
./mvnw test
```
