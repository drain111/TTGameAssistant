package com.ttgameassistant.identity.domain;

/**
 * Port for password hashing. Implemented by infrastructure (Argon2 adapter).
 * Domain defines the contract; Spring-free by design.
 *
 * <p>This abstraction allows swapping hashing algorithms without touching business logic.
 * P1-2 uses Argon2id (Spring Security {@code Argon2PasswordEncoder}); future tasks may
 * revisit if performance becomes critical.
 */
public interface PasswordEncoder {

    /**
     * Hashes a plaintext password. The result is a one-way hash — never reversible.
     *
     * @param plaintext the raw password from the user
     * @return the hashed password for storage
     */
    String encode(String plaintext);

    /**
     * Checks a plaintext password against a stored hash.
     *
     * @param plaintext the raw password from the login attempt
     * @param hashed the hash from the database
     * @return true if the plaintext matches the hash
     */
    boolean matches(String plaintext, String hashed);
}