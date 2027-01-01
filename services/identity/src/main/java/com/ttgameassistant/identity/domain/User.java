package com.ttgameassistant.identity.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * The User aggregate boundary data (AGENTS.md OOP principles: data crossing
 * boundaries is immutable). Domain layer — no Spring imports here.
 *
 * <p>passwordHash is null for OAuth-only users (P1-4); emailVerified starts
 * false and flips when the verification email is confirmed.
 */
public record User(
        UUID id,
        String email,
        String displayName,
        String passwordHash,
        boolean emailVerified,
        Instant createdAt
) {

    public User {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(createdAt, "createdAt");
        if (email.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        if (displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
    }

    public static User unverified(UUID id, String email, String displayName, String passwordHash, Instant createdAt) {
        return new User(id, email, displayName, passwordHash, false, createdAt);
    }

    public User withEmailVerified() {
        return new User(id, email, displayName, passwordHash, true, createdAt);
    }
}