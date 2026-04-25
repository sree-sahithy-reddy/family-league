CREATE TABLE matches (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id),
    home_team_id BIGINT NOT NULL REFERENCES teams(id),
    away_team_id BIGINT NOT NULL REFERENCES teams(id),
    start_time TIMESTAMP NOT NULL,
    lock_time TIMESTAMP NOT NULL,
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
