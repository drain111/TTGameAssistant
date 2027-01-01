package com.ttgameassistant.identity.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Domain invariants for the User aggregate. No Spring, no database — pure
 * record logic. (Hard rule 2: the human runs the tests.)
 */
class UserTest {

    private static final Instant NOW = Instant.parse("2026-12-31T09:00:00Z");

    @Test
    @DisplayName("unverified() starts with emailVerified=false and keeps the given hash")
    void unverifiedStartsFalse() {
        User user = User.unverified(UUID.randomUUID(), "user@example.com", "User", "hash", NOW);

        assertThat(user.emailVerified()).isFalse();
        assertThat(user.passwordHash()).isEqualTo("hash");
        assertThat(user.createdAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("passwordHash may be null (OAuth-only users, P1-4)")
    void passwordHashNullable() {
        User user = User.unverified(UUID.randomUUID(), "oauth@example.com", "OAuth", null, NOW);

        assertThat(user.passwordHash()).isNull();
    }

    @Test
    @DisplayName("withEmailVerified() returns a new verified user, leaving the original untouched")
    void withEmailVerifiedIsImmutable() {
        User original = User.unverified(UUID.randomUUID(), "user@example.com", "User", null, NOW);

        User verified = original.withEmailVerified();

        assertThat(verified.emailVerified()).isTrue();
        assertThat(original.emailVerified()).isFalse();
    }

    @Test
    @DisplayName("blank email or displayName is rejected at construction")
    void blankFieldsRejected() {
        UUID id = UUID.randomUUID();

        assertThatThrownBy(() -> new User(id, "  ", "Name", null, false, NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");

        assertThatThrownBy(() -> new User(id, "user@example.com", "", null, false, NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("displayName");
    }

    @Test
    @DisplayName("null id, email, displayName or createdAt is rejected")
    void nullFieldsRejected() {
        assertThatThrownBy(() -> new User(null, "user@example.com", "Name", null, false, NOW))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new User(UUID.randomUUID(), null, "Name", null, false, NOW))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new User(UUID.randomUUID(), "user@example.com", null, null, false, NOW))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new User(UUID.randomUUID(), "user@example.com", "Name", null, false, null))
                .isInstanceOf(NullPointerException.class);
    }
}