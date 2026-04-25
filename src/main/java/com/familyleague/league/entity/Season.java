package com.familyleague.league.entity;

import com.familyleague.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "seasons")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    public boolean isClosed() {
        return this.status == SeasonStatus.CLOSED;
    }
}
