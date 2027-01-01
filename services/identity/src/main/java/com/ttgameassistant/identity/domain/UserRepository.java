package com.ttgameassistant.identity.domain;

import java.util.Optional;
import java.util.UUID;

/**
 * Port for user persistence. Implemented by infrastructure (JPA adapter).
 * Domain defines the contract; Spring-free by design.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}