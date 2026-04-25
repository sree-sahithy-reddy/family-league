package com.familyleague.match.entity;

import com.familyleague.audit.BaseEntity;
import com.familyleague.league.entity.Season;
import com.familyleague.league.entity.Team;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    // Stored — computed once at creation. Formula: startTime minus matchLockOffsetMinutes.
    @Column(name = "lock_time", nullable = false)
    private LocalDateTime lockTime;

    @Column
    private String venue;

    @Column(name = "match_number")
    private Integer matchNumber;

    public boolean isPredictionOpen() {
        return LocalDateTime.now().isBefore(this.lockTime);
    }
}
