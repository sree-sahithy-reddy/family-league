package com.familyleague.prediction.entity;

import com.familyleague.audit.BaseEntity;
import com.familyleague.league.entity.Team;
import com.familyleague.match.entity.Match;
import com.familyleague.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "match_predictions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchPrediction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_winner_team_id")
    private Team predictedWinner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "predicted_toss_winner_team_id")
    private Team predictedTossWinner;

    @Column(name = "predicted_player_of_match")
    private String predictedPlayerOfMatch;

    // NEVER set from an API. Only ResultService writes this.
    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded = 0;
}
