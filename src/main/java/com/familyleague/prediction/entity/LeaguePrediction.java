package com.familyleague.prediction.entity;

import com.familyleague.audit.BaseEntity;
import com.familyleague.league.entity.Season;
import com.familyleague.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "league_predictions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaguePrediction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Stored as JSON: {"1": teamId, "2": teamId, ...} — position -> teamId
    @Column(name = "team_rankings", columnDefinition = "jsonb", nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private String teamRankings;

    // NEVER set from an API. Only ResultService writes this.
    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded = 0;
}
