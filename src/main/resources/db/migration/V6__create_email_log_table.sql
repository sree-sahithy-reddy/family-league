-- email_log table
CREATE TABLE email_log (
    id              BIGSERIAL PRIMARY KEY,
    recipient_email VARCHAR(255)  NOT NULL,
    event_type      VARCHAR(100)  NOT NULL,
    subject         VARCHAR(500)  NOT NULL,
    body_summary    TEXT,
    status          VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    error_message   TEXT,
    sent_at         TIMESTAMP,
    created_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP     NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(255),
    updated_by      VARCHAR(255),
    is_deleted      BOOLEAN       NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_email_log_recipient        ON email_log(recipient_email);
CREATE INDEX idx_email_log_status           ON email_log(status);
CREATE INDEX idx_email_log_event_type       ON email_log(event_type);
CREATE INDEX idx_email_log_sent_at          ON email_log(sent_at);
CREATE INDEX idx_email_log_is_deleted       ON email_log(is_deleted);
