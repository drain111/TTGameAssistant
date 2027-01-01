-- Flyway V1: users table for identity-service (P1-1).
-- password_hash is nullable: OAuth-only users have no password (P1-4).

CREATE TABLE users (
    id             UUID PRIMARY KEY,
    email          VARCHAR(320) NOT NULL UNIQUE,
    display_name   VARCHAR(64)  NOT NULL,
    password_hash  VARCHAR(255),
    email_verified BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_email ON users (email);