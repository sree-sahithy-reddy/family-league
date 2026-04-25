# TASK 04 — League, Season & Team Module
> Complete TASK 03 before starting this.
> League and Season are the umbrella that all matches, predictions, and results hang off.
> Getting the data model right here is critical — every other module depends on it.

---

## Domain reminder (read before writing any code)

```
League  = umbrella concept (e.g. "IPL")
Season  = one instance of that league (e.g. "IPL 2025")
Team    = independent entity, reusable across seasons
Match   = belongs to a Season (not League directly)

League (1) ──< Season (many)
Season (*) ──< Team (*) via join table: season_team
Season (1) ──< Match (many)         ← TASK 05
Season (1) ──< LeaguePrediction     ← TASK 06
```

---

## What this task builds

```
com.familyleague.league/
├── entity/
│   ├── League.java
│   ├── Season.java
│   ├── Team.java
│   └── SeasonStatus.java (enum)
├── repository/
│   ├── LeagueRepository.java
│   ├── SeasonRepository.java
│   └── TeamRepository.java
├── dto/
│   ├── CreateLeagueRequest.java
│   ├── CreateSeasonRequest.java
│   ├── CreateTeamRequest.java
│   ├── LeagueDto.java
│   ├── SeasonDto.java
│   └── TeamDto.java
├── mapper/
│   ├── LeagueMapper.java
│   ├── SeasonMapper.java
│   └── TeamMapper.java
├── service/
│   ├── LeagueService.java
│   ├── LeagueServiceImpl.java
│   ├── SeasonService.java
│   ├── SeasonServiceImpl.java
│   ├── TeamService.java
│   └── TeamServiceImpl.java
└── controller/
    ├── LeagueController.java
    ├── SeasonController.java
    └── TeamController.java
```

---

## Step 1 — Flyway: create league, season, team tables

Create `src/main/resources/db/migration/V2__create_league_season_team_tables.sql`:

```sql
CREATE TABLE leagues (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE seasons (
    id BIGSERIAL PRIMARY KEY,
    league_id BIGINT NOT NULL REFERENCES leagues(id),
    name VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'UPCOMING',
    league_prediction_lock_time TIMESTAMP,
    first_match_start_time TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE teams (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    short_name VARCHAR(10),
    logo_url VARCHAR(500),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE season_team (
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    team_id BIGINT NOT NULL REFERENCES teams(id),
    PRIMARY KEY (season_id, team_id)
);

CREATE INDEX idx_seasons_league_id ON seasons(league_id);
CREATE INDEX idx_seasons_status ON seasons(status);
```

---

## Step 2 — SeasonStatus enum

Create `com/familyleague/league/entity/SeasonStatus.java`:

```java
package com.familyleague.league.entity;

public enum SeasonStatus {
    UPCOMING,    // created, not yet started
    ACTIVE,      // predictions open, matches being played
    CLOSED       // admin has closed the season — fully immutable
}
```

---

## Step 3 — Entities

**League.java:**
```java
package com.familyleague.league.entity;

import com.familyleague.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "leagues")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class League extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "league", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Season> seasons = new ArrayList<>();
}
```

**Team.java:**
```java
package com.familyleague.league.entity;

import com.familyleague.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teams")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class Team extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "short_name", length = 10)
    private String shortName;

    @Column(name = "logo_url")
    private String logoUrl;
}
```

**Season.java:**
```java
package com.familyleague.league.entity;

import com.familyleague.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "seasons")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class Season extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "league_id", nullable = false)
    private League league;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SeasonStatus status = SeasonStatus.UPCOMING;

    // Computed and stored when the first match is scheduled.
    // = firstMatchStartTime minus leagueLockOffsetMinutes (from config, default 240 min)
    @Column(name = "league_prediction_lock_time")
    private LocalDateTime leaguePredictionLockTime;

    @Column(name = "first_match_start_time")
    private LocalDateTime firstMatchStartTime;

    @ManyToMany
    @JoinTable(
        name = "season_team",
        joinColumns = @JoinColumn(name = "season_id"),
        inverseJoinColumns = @JoinColumn(name = "team_id")
    )
    @Builder.Default
    private Set<Team> teams = new HashSet<>();

    // Convenience: check if this season can still be amended
    public boolean isClosed() {
        return this.status == SeasonStatus.CLOSED;
    }
}
```

---

## Step 4 — Repositories

**LeagueRepository.java:**
```java
package com.familyleague.league.repository;

import com.familyleague.league.entity.League;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeagueRepository extends JpaRepository<League, Long> {
    Page<League> findByIsDeletedFalse(Pageable pageable);
    Page<League> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);
    boolean existsByNameAndIsDeletedFalse(String name);
}
```

**TeamRepository.java:**
```java
package com.familyleague.league.repository;

import com.familyleague.league.entity.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {
    Page<Team> findByIsDeletedFalse(Pageable pageable);
    boolean existsByNameAndIsDeletedFalse(String name);
}
```

**SeasonRepository.java:**
```java
package com.familyleague.league.repository;

import com.familyleague.league.entity.Season;
import com.familyleague.league.entity.SeasonStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeasonRepository extends JpaRepository<Season, Long> {
    Page<Season> findByLeagueIdAndIsDeletedFalse(Long leagueId, Pageable pageable);
    List<Season> findByStatusAndIsDeletedFalse(SeasonStatus status);
}
```

---

## Step 5 — DTOs

Create all DTOs in `com/familyleague/league/dto/`.

**CreateLeagueRequest.java:**
```java
public record CreateLeagueRequest(
    @NotBlank String name,
    String description
) {}
```

**CreateTeamRequest.java:**
```java
public record CreateTeamRequest(
    @NotBlank String name,
    @Size(max = 10) String shortName,
    String logoUrl
) {}
```

**CreateSeasonRequest.java:**
```java
public record CreateSeasonRequest(
    @NotNull Long leagueId,
    @NotBlank String name
) {}
```

**LeagueDto.java, TeamDto.java, SeasonDto.java** — create response DTOs with the fields
the client needs. Do not include `isDeleted`, `createdBy`, `updatedBy` in response DTOs.
Include: `id`, `name`, `description` (league), `status` (season), `leaguePredictionLockTime` (season).

---

## Step 6 — Mappers (MapStruct)

Create mappers in `com/familyleague/league/mapper/`.

**LeagueMapper.java:**
```java
package com.familyleague.league.mapper;

import com.familyleague.league.dto.LeagueDto;
import com.familyleague.league.entity.League;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LeagueMapper {
    LeagueDto toDto(League league);
}
```

Create `SeasonMapper` and `TeamMapper` following the same pattern.

---

## Step 7 — Services

**Important rules for all service implementations in this module:**
- Before any mutation on a `Season`, check `season.isClosed()` and throw `LeagueClosedException` if true.
- When adding a team to a season that is `CLOSED`, throw `LeagueClosedException`.
- Admin closes a season by setting `status = CLOSED` — after that the object is fully immutable.

**LeagueService.java (interface):**
```java
package com.familyleague.league.service;

import com.familyleague.league.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LeagueService {
    LeagueDto createLeague(CreateLeagueRequest request);
    Page<LeagueDto> getAllLeagues(Pageable pageable, String search);
    LeagueDto getLeagueById(Long id);
    LeagueDto updateLeague(Long id, CreateLeagueRequest request);
    void deleteLeague(Long id);   // soft delete
}
```

Create `LeagueServiceImpl`, `SeasonService`, `SeasonServiceImpl`, `TeamService`,
`TeamServiceImpl` following the same interface pattern.

In `SeasonServiceImpl.closeSeaon(Long seasonId)`:
```java
season.setStatus(SeasonStatus.CLOSED);
seasonRepository.save(season);
log.info("Season closed by admin: seasonId={}", seasonId);
// Trigger final leaderboard calculation (TASK 07)
```

---

## Step 8 — Controllers

All admin-mutating endpoints use `@PreAuthorize("hasRole('ADMIN')")`.
Read endpoints use `@PreAuthorize("hasAnyRole('ADMIN', 'USER')")`.

**LeagueController.java (structure — implement all methods):**
```java
@Tag(name = "League", description = "League management — Admin only for mutations")
@RestController
@RequestMapping("/api/v1/leagues")
@RequiredArgsConstructor
public class LeagueController {

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping                          // create
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping                           // list (pageable + search)
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}")                  // get by id
    
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")                  // update
    
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")               // soft delete
}
```

Create `SeasonController` and `TeamController` following the same pattern.

Add a dedicated endpoint on `SeasonController`:
```java
@PreAuthorize("hasRole('ADMIN')")
@PatchMapping("/{id}/close")             // close a season — makes it fully immutable
```

---

## Verification Checklist

Before marking TASK 04 complete, confirm:

- [ ] Flyway V2 migration runs cleanly — all 4 tables exist in `playersdb`
- [ ] `POST /api/v1/leagues` (admin token) creates a league
- [ ] `GET /api/v1/leagues` (any token) returns paginated list
- [ ] `POST /api/v1/seasons` creates a season linked to a league
- [ ] `POST /api/v1/teams` creates a team
- [ ] `PATCH /api/v1/seasons/{id}/close` sets status to `CLOSED`
- [ ] Any mutation on a closed season returns 403 with `LeagueClosedException` message
- [ ] Soft delete sets `is_deleted = true` — record still visible in DB, not in API response
- [ ] `mvn clean compile` runs without errors