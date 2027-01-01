package com.ttgameassistant.identity.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * Application service port for authentication use cases. Keeps the api layer thin:
 * parse/validate → delegate → return. Business logic lives here, not in controllers.
 *
 * <p>Spring-free by design — the domain layer never imports Spring annotations.
 */
public interface AuthService {

    /**
     * Registers a new user. The password is hashed before storage.
     *
     * @param email the user's email (must be unique)
     * @param plaintextPassword the raw password (hashed by the encoder)
     * @param displayName the user's public display name
     * @return the created user (with generated id and hash, not plaintext)
     * @throws EmailAlreadyRegisteredException if the email is taken
     */
    User register(String email, String plaintextPassword, String displayName);

    /**
     * Authenticates a user by email and password.
     *
     * <p>Returns {@link Optional#empty()} for both unknown email and wrong password —
     * the API never reveals whether an email exists (uniform 401).
     *
     * @param email the user's email
     * @param plaintextPassword the raw password
     * @return the authenticated user, or empty if credentials are invalid
     */
    Optional<User> login(String email, String plaintextPassword);
}