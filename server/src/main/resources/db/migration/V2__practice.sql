-- Extra practice and mistakes-queue answers (any number per day).

CREATE TABLE IF NOT EXISTS practice_answers (
    id           TEXT    PRIMARY KEY,
    question_id  TEXT    NOT NULL,
    chosen       INT     NOT NULL,
    correct      BOOLEAN NOT NULL,
    mode         TEXT    NOT NULL CHECK (mode IN ('PRACTICE', 'MISTAKES')),
    day          BIGINT  NOT NULL,
    answered_at  BIGINT  NOT NULL,
    xp           INT     NOT NULL DEFAULT 0
);
