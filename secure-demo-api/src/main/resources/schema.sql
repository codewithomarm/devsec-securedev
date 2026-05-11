-- ─────────────────────────────────────────────────────────────────────────────
-- secure_demo schema
-- Runs once when the PostgreSQL container starts (mapped as an init script).
-- ─────────────────────────────────────────────────────────────────────────────

CREATE EXTENSION IF NOT EXISTS "pgcrypto";  -- needed for gen_random_uuid() fallback

CREATE TABLE IF NOT EXISTS app_user (
    id            UUID         NOT NULL DEFAULT gen_random_uuid(),
    username      VARCHAR(30)  NOT NULL,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(72)  NOT NULL,   -- bcrypt output is always 60 chars, 72 gives headroom

    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT uq_app_user_email    UNIQUE (email)
);

-- Index used by the login query (username lookup)
CREATE INDEX IF NOT EXISTS idx_app_user_username ON app_user (username);