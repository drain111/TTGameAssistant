package com.ttgameassistant.identity.infrastructure;

import com.ttgameassistant.identity.domain.PasswordEncoder;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that the Argon2 encoder produces valid hashes and can match them.
 * No Spring context needed — the encoder is pure Java.
 */
class SpringSecurityArgon2PasswordEncoderTest {

    private final PasswordEncoder encoder = new SpringSecurityArgon2PasswordEncoder();

    @Test
    void encode_producesNonEmptyHash() {
        String hash = encoder.encode("plaintext123");

        assertThat(hash).isNotNull().isNotEmpty();
        assertThat(hash).doesNotContain("plaintext123");
    }

    @Test
    void encode_producesDifferentHashesForSameInput() {
        String hash1 = encoder.encode("samePassword");
        String hash2 = encoder.encode("samePassword");

        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    void matches_returnsTrue_forCorrectPassword() {
        String hash = encoder.encode("correctPassword");

        boolean matches = encoder.matches("correctPassword", hash);

        assertThat(matches).isTrue();
    }

    @Test
    void matches_returnsFalse_forWrongPassword() {
        String hash = encoder.encode("correctPassword");

        boolean matches = encoder.matches("wrongPassword", hash);

        assertThat(matches).isFalse();
    }
}