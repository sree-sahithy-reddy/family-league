package com.familyleague.result.entity;

import com.familyleague.audit.BaseEntity;
import com.familyleague.league.entity.Team;
import com.familyleague.match.entity.Match;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "match_results")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchResult extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false, unique = true)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_team_id")
    private Team winnerTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "toss_winner_team_id")
    private Team tossWinnerTeam;

    @Column(name = "player_of_match")
    private String playerOfMatch;

    @Column(name = "is_tie", nullable = false)
    private boolean isTie = false;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;
}
