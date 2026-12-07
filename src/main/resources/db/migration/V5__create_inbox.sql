-- What people choose to send the developer (second review): a task of their own to offer everyone, and feedback.
-- Sent only when the person presses "send". Nothing ties a row to a person: no account, no address, no phone.
-- Kept for 180 days at most (InboxService.KEEP), and deleted by the developer once handled.

CREATE TABLE suggestions (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- The task, as the person wrote it (the same 40 characters at most as on the page).
    text       VARCHAR(40)  NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL
);

CREATE TABLE feedback (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- How much "שכנים" helps, 1 (not at all) to 5 (very much), or nothing.
    rating     SMALLINT     CHECK (rating BETWEEN 1 AND 5),
    -- What's missing, in the person's words, or nothing.
    missing    VARCHAR(500),
    created_at TIMESTAMPTZ  NOT NULL,
    CHECK (rating IS NOT NULL OR missing IS NOT NULL)
);

CREATE INDEX suggestions_created ON suggestions (created_at);
CREATE INDEX feedback_created ON feedback (created_at);
