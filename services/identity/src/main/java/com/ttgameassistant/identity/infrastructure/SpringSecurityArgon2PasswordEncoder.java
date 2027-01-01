package com.ttgameassistant.identity.infrastructure;

import com.ttgameassistant.identity.domain.PasswordEncoder;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Argon2id password encoder — pure Java, no JNI/native dependency.
 *
 * <p>Argon2id is memory-hard: it forces the attacker to use large amounts of RAM,
 * making GPU/ASIC attacks expensive. This is the current OWASP recommendation
 * for password hashing (2027). Spring Security's encoder is the reference implementation.
 *
 * <p>Tuning parameters (defaults from Spring Security):
 * <ul>
 *   <li>saltLength: 16 bytes</li>
 *   <li>hashLength: 32 bytes</li>
 *   <li>parallelism: 1</li>
 *   <li>memory: 16384 KiB (16 MiB)</li>
 *   <li>iterations: 2</li>
 * </ul>
 *
 * <p>The domain layer depends on the {@link PasswordEncoder} port, not this class —
 * swapping algorithms never touches business logic.
 */
@Component
class SpringSecurityArgon2PasswordEncoder implements PasswordEncoder {

    private final Argon2PasswordEncoder delegate;

    SpringSecurityArgon2PasswordEncoder() {
        this.delegate = new Argon2PasswordEncoder(16, 32, 1, 16384, 2);
    }

    @Override
    public String encode(String plaintext) {
        return delegate.encode(plaintext);
    }

    @Override
    public boolean matches(String plaintext, String hashed) {
        return delegate.matches(plaintext, hashed);
    }
}