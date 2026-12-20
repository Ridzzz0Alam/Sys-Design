-- Sys Design progress schema (personal, single user).

CREATE TABLE IF NOT EXISTS answers (
    day          BIGINT PRIMARY KEY,          -- epoch day; one daily question per day
    question_id  TEXT    NOT NULL,
    chosen       INT     NOT NULL,
    correct      BOOLEAN NOT NULL,
    answered_at  BIGINT  NOT NULL
);

CREATE TABLE IF NOT EXISTS flashcard_reviews (
    card_id        TEXT PRIMARY KEY,
    ease           DOUBLE PRECISION NOT NULL,
    interval_days  INT    NOT NULL,
    reps           INT    NOT NULL,
    due_day        BIGINT NOT NULL,
    lapses         INT    NOT NULL,
    last_reviewed  BIGINT NOT NULL,
    introduced_day BIGINT NOT NULL DEFAULT -1
);

CREATE TABLE IF NOT EXISTS game_scores (
    id        TEXT PRIMARY KEY,
    game      TEXT   NOT NULL,
    day       BIGINT NOT NULL,
    score     INT    NOT NULL,
    millis    BIGINT NOT NULL,
    played_at BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS daily_xp (
    day BIGINT PRIMARY KEY,
    xp  INT NOT NULL
);

CREATE TABLE IF NOT EXISTS streak_days (
    day    BIGINT NOT NULL,
    kind   TEXT   NOT NULL CHECK (kind IN ('active', 'frozen')),
    PRIMARY KEY (day, kind)
);

CREATE TABLE IF NOT EXISTS settings (
    key   TEXT PRIMARY KEY,
    value TEXT NOT NULL
);
