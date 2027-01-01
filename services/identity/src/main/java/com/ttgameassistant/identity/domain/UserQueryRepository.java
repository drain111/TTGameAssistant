package com.ttgameassistant.identity.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Read-side port (hand-written SQL output path, human decision 2026-12-31).
 * Implemented by {@code infrastructure/JdbcUserQueryRepository}. Kept separate
 * from {@link UserRepository} (the ORM write path) so read queries never pull
 * in ORM session behavior.
 */
public interface UserQueryRepository {

    Optional<User> findById(UUID id);

    /** Case-insensitive partial match on email or displayName; empty search returns everyone, newest first. */
    List<User> search(String query, int limit, int offset);

    long countAll();
}