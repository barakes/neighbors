-- "Remind me later": one reminder per phone, asked for by the person, sent once and then deleted.
-- Not tied to any account: only the phone's push address and its two keys (to encrypt the message for it),
-- and when to send. The task itself is never here: it stays on the phone.

CREATE TABLE reminders (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- The push service's address for this phone (Google, Apple, Mozilla...). One reminder per phone.
    endpoint   VARCHAR(1000) NOT NULL UNIQUE,
    -- The phone's public key (65 bytes) and secret (16 bytes), base64url, as the browser gives them.
    p256dh     VARCHAR(100)  NOT NULL,
    auth       VARCHAR(50)   NOT NULL,
    due_at     TIMESTAMPTZ   NOT NULL
);

CREATE INDEX reminders_due ON reminders (due_at);
