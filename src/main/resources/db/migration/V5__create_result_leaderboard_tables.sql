CREATE TABLE match_results (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL UNIQUE REFERENCES matches(id),
    winner_team_id BIGINT REFERENCES teams(id),
    toss_winner_team_id BIGINT REFERENCES teams(id),
    player_of_match VARCHAR(255),
    is_tie BOOLEAN NOT NULL DEFAULT FALSE,
    published_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE leaderboard (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    user_id BIGINT NOT NULL REFERENCES users(id),
    total_points INT NOT NULL DEFAULT 0,
    rank INT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE(season_id, user_id)
);

CREATE INDEX idx_leaderboard_season_rank ON leaderboard(season_id, rank);
CREATE INDEX idx_match_results_match_id ON match_results(match_id);
