# TASK 05 — Match Module
> Complete TASK 04 before starting this.
> Matches belong to Seasons. Lock time is computed and stored here — predictions depend on it.

---

## What this task builds

```
com.familyleague.match/
├── entity/
│   └── Match.java
├── repository/
│   └── MatchRepository.java
├── dto/
│   ├── CreateMatchRequest.java
│   └── MatchDto.java
├── mapper/
│   └── MatchMapper.java
├── service/
│   ├── MatchService.java
│   └── MatchServiceImpl.java
└── controller/
    └── MatchController.java
```

---

## Step 1 — Flyway: create matches table

Create `src/main/resources/db/migration/V3__create_matches_table.sql`:

```sql
CREATE TABLE matches (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    home_team_id BIGINT NOT NULL REFERENCES teams(id),
    away_team_id BIGINT NOT NULL REFERENCES teams(id),
    start_time TIMESTAMP NOT NULL,
    lock_time TIMESTAMP NOT NULL,       -- computed: start_time minus match-lock-offset (default 60 min)
    venue VARCHAR(255),
    match_number INT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_matches_season_id ON matches(season_id);
CREATE INDEX idx_matches_lock_time ON matches(lock_time);
CREATE INDEX idx_matches_start_time ON matches(start_time);
```

---

## Step 2 — Match entity

Create `com/familyleague/match/entity/Match.java`:

```java
package com.familyleague.match.entity;

import com.familyleague.audit.BaseEntity;
import com.familyleague.league.entity.Season;
import com.familyleague.league.entity.Team;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class Match extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "home_team_id", nullable = false)
    private Team homeTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "away_team_id", nullable = false)
    private Team awayTeam;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    // Stored — computed once at creation. Do NOT derive at runtime.
    // Formula: startTime minus matchLockOffsetMinutes (from AppProperties, default 60)
    @Column(name = "lock_time", nullable = false)
    private LocalDateTime lockTime;

    @Column
    private String venue;

    @Column(name = "match_number")
    private Integer matchNumber;

    // Convenience: is the prediction window still open?
    public boolean isPredictionOpen() {
        return LocalDateTime.now().isBefore(this.lockTime);
    }
}
```

---

## Step 3 — MatchRepository

```java
package com.familyleague.match.repository;

import com.familyleague.match.entity.Match;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

    Page<Match> findBySeasonIdAndIsDeletedFalse(Long seasonId, Pageable pageable);

    Optional<Match> findByIdAndIsDeletedFalse(Long id);

    // Used by scheduler to find upcoming matches for reminder emails
    @Query("SELECT m FROM Match m WHERE m.lockTime BETWEEN :from AND :to AND m.isDeleted = false")
    List<Match> findMatchesWithLockTimeBetween(LocalDateTime from, LocalDateTime to);
}
```

---

## Step 4 — DTOs

**CreateMatchRequest.java:**
```java
public record CreateMatchRequest(
    @NotNull Long seasonId,
    @NotNull Long homeTeamId,
    @NotNull Long awayTeamId,
    @NotNull @Future LocalDateTime startTime,
    String venue,
    Integer matchNumber
) {}
```

**MatchDto.java** — include: `id`, `seasonId`, `homeTeam`, `awayTeam`, `startTime`,
`lockTime`, `venue`, `matchNumber`, `predictionOpen` (derived from `isPredictionOpen()`).

---

## Step 5 — MatchService

**MatchService.java (interface):**
```java
public interface MatchService {
    MatchDto createMatch(CreateMatchRequest request);
    Page<MatchDto> getMatchesBySeason(Long seasonId, Pageable pageable);
    MatchDto getMatchById(Long id);
    void deleteMatch(Long id);    // soft delete — only if season is not CLOSED
}
```

**MatchServiceImpl.java — key rules:**

When creating a match:
1. Load and verify the season exists and is not `CLOSED`.
2. Compute `lockTime = startTime minus appProperties.getPrediction().getMatchLockOffsetMinutes()`.
3. If this is the earliest match in the season, update `season.firstMatchStartTime` and
   recompute `season.leaguePredictionLockTime = firstMatchStartTime minus leagueLockOffsetMinutes`.
4. Save both match and season.

```java
@Override
public MatchDto createMatch(CreateMatchRequest request) {
    Season season = seasonRepository.findById(request.seasonId())
            .orElseThrow(() -> new ResourceNotFoundException("Season", request.seasonId()));

    if (season.isClosed()) {
        throw new LeagueClosedException("Cannot add matches to a closed season.");
    }

    LocalDateTime lockTime = request.startTime()
            .minusMinutes(appProperties.getPrediction().getMatchLockOffsetMinutes());

    Match match = Match.builder()
            .season(season)
            .homeTeam(teamRepository.getReferenceById(request.homeTeamId()))
            .awayTeam(teamRepository.getReferenceById(request.awayTeamId()))
            .startTime(request.startTime())
            .lockTime(lockTime)
            .venue(request.venue())
            .matchNumber(request.matchNumber())
            .build();

    match = matchRepository.save(match);
    updateSeasonFirstMatchAndLockTime(season, request.startTime());

    log.info("Match created: id={}, season={}, lockTime={}", match.getId(), season.getId(), lockTime);
    return matchMapper.toDto(match);
}

private void updateSeasonFirstMatchAndLockTime(Season season, LocalDateTime candidateStartTime) {
    if (season.getFirstMatchStartTime() == null ||
            candidateStartTime.isBefore(season.getFirstMatchStartTime())) {
        season.setFirstMatchStartTime(candidateStartTime);
        season.setLeaguePredictionLockTime(candidateStartTime
                .minusMinutes(appProperties.getPrediction().getLeagueLockOffsetMinutes()));
        seasonRepository.save(season);
        log.info("Season {} league prediction lock time updated to: {}",
                season.getId(), season.getLeaguePredictionLockTime());
    }
}
```

---

## Step 6 — MatchController

```java
@Tag(name = "Match", description = "Match scheduling within a season")
@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
public class MatchController {

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<MatchDto>> createMatch(
            @Valid @RequestBody CreateMatchRequest request) { ... }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/season/{seasonId}")
    public ResponseEntity<ApiResponse<Page<MatchDto>>> getMatchesBySeason(
            @PathVariable Long seasonId,
            @PageableDefault(size = 10, sort = "startTime") Pageable pageable) { ... }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MatchDto>> getMatchById(@PathVariable Long id) { ... }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMatch(@PathVariable Long id) { ... }
}
```

---

## Verification Checklist

- [ ] Flyway V3 migration creates the `matches` table cleanly
- [ ] `POST /api/v1/matches` (admin) creates a match and stores `lockTime` correctly
- [ ] Creating the first match in a season updates `season.leaguePredictionLockTime`
- [ ] `GET /api/v1/matches/season/{seasonId}` returns paginated, sorted list
- [ ] Creating a match on a CLOSED season returns 403
- [ ] `lockTime` is always `startTime - 60 minutes` (from config)
- [ ] `mvn clean compile` passes