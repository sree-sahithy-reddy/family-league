CREATE TABLE match_predictions (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL REFERENCES matches(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    predicted_winner_team_id BIGINT REFERENCES teams(id),
    predicted_toss_winner_team_id BIGINT REFERENCES teams(id),
    predicted_player_of_match VARCHAR(255),
    points_awarded INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE(match_id, user_id)
);

CREATE TABLE league_predictions (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    team_rankings JSONB NOT NULL,
    points_awarded INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE(season_id, user_id)
);

CREATE INDEX idx_match_predictions_match_user ON match_predictions(match_id, user_id);
CREATE INDEX idx_match_predictions_user ON match_predictions(user_id);
CREATE INDEX idx_league_predictions_season_user ON league_predictions(season_id, user_id);
